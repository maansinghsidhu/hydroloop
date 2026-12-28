package com.northfield.hydroloop.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.hydroloop.R
import com.northfield.hydroloop.data.ai.AiBalanceAnalysis
import com.northfield.hydroloop.data.ai.ManifoldAiAdvisor
import com.northfield.hydroloop.data.billing.BillingManager
import com.northfield.hydroloop.data.billing.BillingUiState
import com.northfield.hydroloop.data.db.HydronicDatabase
import com.northfield.hydroloop.data.db.ProjectEntity
import com.northfield.hydroloop.data.db.ZoneEntity
import com.northfield.hydroloop.data.prefs.AppPreferences
import com.northfield.hydroloop.data.prefs.UserPreferencesState
import com.northfield.hydroloop.data.sync.CloudSyncRepository
import com.northfield.hydroloop.data.sync.CloudSyncState
import com.northfield.hydroloop.data.sync.SyncProjectPayload
import com.northfield.hydroloop.domain.AppTier
import com.northfield.hydroloop.domain.CutListExporter
import com.northfield.hydroloop.domain.FloorConstruction
import com.northfield.hydroloop.domain.FloorCovering
import com.northfield.hydroloop.domain.GlycolMix
import com.northfield.hydroloop.domain.HydronicCalculator
import com.northfield.hydroloop.domain.ManifoldSummary
import com.northfield.hydroloop.domain.PexSize
import com.northfield.hydroloop.domain.SpacingComparisonRow
import com.northfield.hydroloop.domain.TubingSpacing
import com.northfield.hydroloop.domain.ZoneInput
import com.northfield.hydroloop.widget.ManifoldGlanceWidget
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class CanvasStageMode {
    SERPENTINE_GRID,
    MANIFOLD_DIALS,
}

sealed interface InspectorSheet {
    data object None : InspectorSheet
    data class ZoneEditor(val zone: ZoneInput?, val isNew: Boolean) : InspectorSheet
    data object CutList : InspectorSheet
    data object ProjectsAndGlycol : InspectorSheet
    data object AiAdvisor : InspectorSheet
    data object ProAndSync : InspectorSheet
}

sealed interface DeckEvent {
    data class ShareText(val text: String, val subject: String) : DeckEvent
    data class ShareFile(val uri: Uri, val mimeType: String, val title: String) : DeckEvent
    data class ToastMessage(val message: String) : DeckEvent
}

data class HydroLoopUiState(
    val projects: List<ProjectEntity> = emptyList(),
    val activeProject: ProjectEntity? = null,
    val zones: List<ZoneInput> = emptyList(),
    val selectedZoneId: String? = null,
    val manifoldSummary: ManifoldSummary = HydronicCalculator.calculateManifold(
        projectName = "",
        zones = emptyList(),
    ),
    val spacingMatrix: List<SpacingComparisonRow> = emptyList(),
    val canvasMode: CanvasStageMode = CanvasStageMode.SERPENTINE_GRID,
    val activeSheet: InspectorSheet = InspectorSheet.None,
    val preferences: UserPreferencesState = UserPreferencesState(),
    val billing: BillingUiState = BillingUiState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val aiLoading: Boolean = false,
    val aiAnalysis: AiBalanceAnalysis? = null,
    val isLoaded: Boolean = false,
) {
    val activeTier: AppTier
        get() = if (preferences.hasProAccess) AppTier.PRO else AppTier.FREE

    val selectedZoneResult
        get() = manifoldSummary.zoneResults.firstOrNull { it.zoneId == selectedZoneId }
            ?: manifoldSummary.zoneResults.firstOrNull()
}

@OptIn(ExperimentalCoroutinesApi::class)
class HydroLoopViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {

    private val dao = HydronicDatabase.getInstance(application).hydronicDao()
    private val prefs = AppPreferences(application)
    private val aiAdvisor = ManifoldAiAdvisor(application)
    private val cloudSyncRepo = CloudSyncRepository(application)
    private val billingManager = BillingManager(application) { hasPro ->
        prefs.setProUnlockedByBilling(hasPro)
    }

    private val selectedZoneIdFlow = savedStateHandle.getStateFlow<String?>("selected_zone_id", null)
    private val canvasModeFlow = MutableStateFlow(
        runCatching {
            CanvasStageMode.valueOf(savedStateHandle["canvas_mode"] ?: CanvasStageMode.SERPENTINE_GRID.name)
        }.getOrDefault(CanvasStageMode.SERPENTINE_GRID),
    )
    private val activeSheetFlow = MutableStateFlow(restoreSheet(savedStateHandle["active_sheet_kind"]))
    private val aiLoadingFlow = MutableStateFlow(false)
    private val aiAnalysisFlow = MutableStateFlow<AiBalanceAnalysis?>(null)

    private val _events = MutableSharedFlow<DeckEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<DeckEvent> = _events.asSharedFlow()

    private val projectsFlow = dao.observeProjects()
    private val prefsFlow = prefs.preferencesFlow

    private val activeProjectAndZonesFlow = combine(projectsFlow, prefsFlow) { projects, prefState ->
        projects to (projects.firstOrNull { it.id == prefState.activeProjectId } ?: projects.firstOrNull())
    }.flatMapLatest { (projects, activeProj) ->
        if (activeProj == null) {
            flowOf(Triple(projects, null, emptyList()))
        } else {
            dao.observeZonesForProject(activeProj.id).let { zFlow ->
                kotlinx.coroutines.flow.combine(flowOf(projects to activeProj), zFlow) { (pList, active), zList ->
                    Triple(pList, active, zList.map { it.toDomain() })
                }
            }
        }
    }

    val uiState: StateFlow<HydroLoopUiState> = combine(
        activeProjectAndZonesFlow,
        prefsFlow,
        selectedZoneIdFlow,
        canvasModeFlow,
        activeSheetFlow,
        billingManager.state,
        cloudSyncRepo.state,
        aiLoadingFlow,
        aiAnalysisFlow,
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val triple = arr[0] as Triple<List<ProjectEntity>, ProjectEntity?, List<ZoneInput>>
        val prefState = arr[1] as UserPreferencesState
        val selectedZoneId = arr[2] as String?
        val canvasMode = arr[3] as CanvasStageMode
        val activeSheet = arr[4] as InspectorSheet
        val billing = arr[5] as BillingUiState
        val syncState = arr[6] as CloudSyncState
        val aiLoading = arr[7] as Boolean
        val aiAnalysis = arr[8] as AiBalanceAnalysis?

        val projects = triple.first
        val activeProject = triple.second
        val zones = triple.third
        val glycol = activeProject?.let {
            runCatching { GlycolMix.valueOf(it.glycolMix) }.getOrDefault(GlycolMix.WATER_0)
        } ?: GlycolMix.WATER_0
        val capFt = activeProject?.maxLoopCapFt ?: 300.0
        val projName = activeProject?.name ?: getApplication<Application>().getString(R.string.default_project_name)

        val summary = HydronicCalculator.calculateManifold(
            projectName = projName,
            zones = zones,
            glycolMix = glycol,
            maxLoopCapFt = capFt,
        )
        val matrix = if (zones.isNotEmpty()) {
            HydronicCalculator.buildSpacingMatrix(zones, glycol, capFt)
        } else {
            emptyList()
        }

        HydroLoopUiState(
            projects = projects,
            activeProject = activeProject,
            zones = zones,
            selectedZoneId = selectedZoneId ?: zones.firstOrNull()?.id,
            manifoldSummary = summary,
            spacingMatrix = matrix,
            canvasMode = canvasMode,
            activeSheet = activeSheet,
            preferences = prefState,
            billing = billing,
            cloudSync = syncState,
            aiLoading = aiLoading,
            aiAnalysis = aiAnalysis,
            isLoaded = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HydroLoopUiState(),
    )

    init {
        billingManager.startConnection()
        seedDefaultProjectIfEmpty()
    }

    private fun seedDefaultProjectIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = dao.getAllProjects()
            if (existing.isEmpty()) {
                val app = getApplication<Application>()
                val defaultProjectId = "default_nordic_slab"
                dao.upsertProject(
                    ProjectEntity(
                        id = defaultProjectId,
                        name = app.getString(R.string.default_project_name),
                        glycolMix = GlycolMix.WATER_0.name,
                        maxLoopCapFt = 300.0,
                    ),
                )
                val initialZones = listOf(
                    ZoneInput(
                        id = "zone_living_kitchen",
                        name = app.getString(R.string.default_zone_1),
                        lengthFt = 24.0,
                        widthFt = 18.0,
                        targetBtuPerSqFt = 24.0,
                        floorConstruction = FloorConstruction.SLAB_ON_GRADE,
                        floorCovering = FloorCovering.ENGINEERED_WOOD,
                        tubingSpacing = TubingSpacing.SPACING_9_IN,
                        pexSize = PexSize.PEX_HALF_INCH,
                        deltaTF = 15.0,
                        leaderLengthFt = 20.0,
                    ),
                    ZoneInput(
                        id = "zone_bath_entry",
                        name = app.getString(R.string.default_zone_2),
                        lengthFt = 14.0,
                        widthFt = 10.0,
                        targetBtuPerSqFt = 28.0,
                        floorConstruction = FloorConstruction.THIN_POUR_GYPCRETE,
                        floorCovering = FloorCovering.CERAMIC_TILE,
                        tubingSpacing = TubingSpacing.SPACING_6_IN,
                        pexSize = PexSize.PEX_HALF_INCH,
                        deltaTF = 12.0,
                        leaderLengthFt = 18.0,
                    ),
                )
                dao.upsertZones(
                    initialZones.mapIndexed { idx, z ->
                        ZoneEntity.fromDomain(defaultProjectId, z, idx)
                    },
                )
                prefs.setActiveProjectId(defaultProjectId)
                ManifoldGlanceWidget.refreshAll(app)
            }
        }
    }

    fun onResume() {
        billingManager.refreshPurchases()
        cloudSyncRepo.refreshAuthState()
    }

    fun setCanvasMode(mode: CanvasStageMode) {
        savedStateHandle["canvas_mode"] = mode.name
        canvasModeFlow.value = mode
    }

    fun selectZone(zoneId: String) {
        savedStateHandle["selected_zone_id"] = zoneId
        selectedZoneIdFlow.value = zoneId
    }

    fun openSheet(sheet: InspectorSheet) {
        savedStateHandle["active_sheet_kind"] = sheetToKind(sheet)
        activeSheetFlow.value = sheet
    }

    fun closeSheet() {
        savedStateHandle["active_sheet_kind"] = "NONE"
        activeSheetFlow.value = InspectorSheet.None
    }

    fun updateActiveZoneSpacing(spacing: TubingSpacing) {
        val state = uiState.value
        val activeProj = state.activeProject ?: return
        val targetZone = state.zones.firstOrNull { it.id == state.selectedZoneId }
            ?: state.zones.firstOrNull()
            ?: return
        val sortIdx = state.zones.indexOfFirst { it.id == targetZone.id }.coerceAtLeast(0)
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertZone(
                ZoneEntity.fromDomain(
                    projectId = activeProj.id,
                    zone = targetZone.copy(tubingSpacing = spacing),
                    sortOrder = sortIdx,
                ),
            )
            ManifoldGlanceWidget.refreshAll(getApplication())
        }
    }

    fun saveZone(zone: ZoneInput, isNew: Boolean) {
        val state = uiState.value
        val activeProj = state.activeProject ?: return
        val sortIdx = if (isNew) {
            state.zones.size
        } else {
            state.zones.indexOfFirst { it.id == zone.id }.let { if (it >= 0) it else state.zones.size }
        }
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertZone(ZoneEntity.fromDomain(activeProj.id, zone, sortIdx))
            savedStateHandle["selected_zone_id"] = zone.id
            savedStateHandle["active_sheet_kind"] = "NONE"
            activeSheetFlow.value = InspectorSheet.None
            ManifoldGlanceWidget.refreshAll(getApplication())
        }
    }

    fun deleteZone(zoneId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteZone(zoneId)
            if (selectedZoneIdFlow.value == zoneId) {
                savedStateHandle["selected_zone_id"] = null
            }
            savedStateHandle["active_sheet_kind"] = "NONE"
            activeSheetFlow.value = InspectorSheet.None
            ManifoldGlanceWidget.refreshAll(getApplication())
        }
    }

    fun selectProject(projectId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            prefs.setActiveProjectId(projectId)
            savedStateHandle["selected_zone_id"] = null
            ManifoldGlanceWidget.refreshAll(getApplication())
        }
    }

    fun createProject(name: String) {
        val state = uiState.value
        if (state.activeTier == AppTier.FREE && state.projects.isNotEmpty()) {
            activeSheetFlow.value = InspectorSheet.ProAndSync
            return
        }
        val cleanName = name.trim().take(60)
        if (cleanName.isBlank()) return
        val newId = "proj_${UUID.randomUUID()}"
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertProject(
                ProjectEntity(
                    id = newId,
                    name = cleanName,
                    glycolMix = GlycolMix.WATER_0.name,
                    maxLoopCapFt = 300.0,
                ),
            )
            dao.upsertZone(
                ZoneEntity.fromDomain(
                    projectId = newId,
                    zone = ZoneInput(
                        id = "zone_${UUID.randomUUID()}",
                        name = getApplication<Application>().getString(R.string.default_zone_1),
                        lengthFt = 20.0,
                        widthFt = 15.0,
                    ),
                    sortOrder = 0,
                ),
            )
            prefs.setActiveProjectId(newId)
            savedStateHandle["selected_zone_id"] = null
            ManifoldGlanceWidget.refreshAll(getApplication())
        }
    }

    fun updateActiveProjectGlycol(mix: GlycolMix) {
        val state = uiState.value
        if (mix != GlycolMix.WATER_0 && state.activeTier == AppTier.FREE) {
            activeSheetFlow.value = InspectorSheet.ProAndSync
            return
        }
        val activeProj = state.activeProject ?: return
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertProject(activeProj.copy(glycolMix = mix.name, updatedAtMs = System.currentTimeMillis()))
            ManifoldGlanceWidget.refreshAll(getApplication())
        }
    }

    fun updateActiveProjectLoopCap(capFt: Double) {
        val activeProj = uiState.value.activeProject ?: return
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertProject(
                activeProj.copy(
                    maxLoopCapFt = capFt.coerceIn(250.0, 300.0),
                    updatedAtMs = System.currentTimeMillis(),
                ),
            )
            ManifoldGlanceWidget.refreshAll(getApplication())
        }
    }

    fun sharePlainTextCutList() {
        val summary = uiState.value.manifoldSummary
        val text = CutListExporter.toPlainText(summary)
        _events.tryEmit(DeckEvent.ShareText(text = text, subject = summary.projectName))
    }

    fun exportCsvCutList() {
        val app = getApplication<Application>()
        val summary = uiState.value.manifoldSummary
        viewModelScope.launch(Dispatchers.IO) {
            val csv = CutListExporter.toCsv(summary)
            val file = File(app.cacheDir, "exports/hydroloop-cutlist.csv")
            val ok = runCatching {
                file.parentFile?.mkdirs()
                file.writeText(csv, Charsets.UTF_8)
                true
            }.getOrDefault(false)
            if (ok) {
                val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
                _events.emit(
                    DeckEvent.ShareFile(
                        uri = uri,
                        mimeType = "text/csv",
                        title = app.getString(R.string.export_success_csv),
                    ),
                )
            } else {
                _events.emit(DeckEvent.ToastMessage(app.getString(R.string.export_error_generic)))
            }
        }
    }

    fun exportBrandedPdf() {
        val state = uiState.value
        if (state.activeTier == AppTier.FREE) {
            activeSheetFlow.value = InspectorSheet.ProAndSync
            return
        }
        val app = getApplication<Application>()
        val summary = state.manifoldSummary
        viewModelScope.launch(Dispatchers.IO) {
            val file = File(app.cacheDir, "exports/hydroloop-schedule.pdf")
            val ok = CutListExporter.writePdfSchedule(summary, file)
            if (ok) {
                val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
                _events.emit(
                    DeckEvent.ShareFile(
                        uri = uri,
                        mimeType = "application/pdf",
                        title = app.getString(R.string.export_success_pdf),
                    ),
                )
            } else {
                _events.emit(DeckEvent.ToastMessage(app.getString(R.string.export_error_generic)))
            }
        }
    }

    fun exportBackupJson() {
        val state = uiState.value
        val activeProj = state.activeProject ?: return
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            val payload = CutListExporter.toBackupJson(
                projectName = activeProj.name,
                glycolMix = state.manifoldSummary.glycolMix,
                maxLoopCapFt = activeProj.maxLoopCapFt,
                zones = state.zones,
            )
            val file = File(app.cacheDir, "exports/hydroloop-backup.json")
            runCatching {
                file.parentFile?.mkdirs()
                file.writeText(payload, Charsets.UTF_8)
                val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
                _events.emit(
                    DeckEvent.ShareFile(
                        uri = uri,
                        mimeType = "application/json",
                        title = activeProj.name,
                    ),
                )
            }
        }
    }

    fun importBackupJson(uri: Uri) {
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            val rawBytes = runCatching {
                app.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
            }.getOrDefault(ByteArray(0))

            val parsed = CutListExporter.parseBackupJson(rawBytes)
            parsed.onSuccess { payload ->
                val projId = "import_${UUID.randomUUID()}"
                dao.upsertProject(
                    ProjectEntity(
                        id = projId,
                        name = payload.projectName,
                        glycolMix = payload.glycolMix.name,
                        maxLoopCapFt = payload.maxLoopCapFt,
                    ),
                )
                dao.upsertZones(
                    payload.zones.mapIndexed { idx, z ->
                        ZoneEntity.fromDomain(projId, z.copy(id = "z_${UUID.randomUUID()}"), idx)
                    },
                )
                prefs.setActiveProjectId(projId)
                ManifoldGlanceWidget.refreshAll(app)
                _events.emit(DeckEvent.ToastMessage(app.getString(R.string.import_success)))
            }.onFailure {
                _events.emit(DeckEvent.ToastMessage(app.getString(R.string.import_error)))
            }
        }
    }

    fun analyzePhotoUri(uri: Uri?) {
        val state = uiState.value
        if (state.activeTier == AppTier.FREE) {
            activeSheetFlow.value = InspectorSheet.ProAndSync
            return
        }
        val app = getApplication<Application>()
        viewModelScope.launch {
            aiLoadingFlow.value = true
            val bitmap: Bitmap? = withContext(Dispatchers.IO) {
                uri?.let {
                    runCatching {
                        app.contentResolver.openInputStream(it)?.use { stream ->
                            val bytes = stream.readBytes()
                            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        }
                    }.getOrNull()
                }
            }
            val result = aiAdvisor.analyzeManifoldOrSketch(
                bitmap = bitmap,
                activeProjectName = state.manifoldSummary.projectName,
                currentZoneCount = state.zones.size,
            )
            aiAnalysisFlow.value = result
            aiLoadingFlow.value = false
        }
    }

    fun applyAiSuggestedZones() {
        val analysis = aiAnalysisFlow.value ?: return
        val activeProj = uiState.value.activeProject ?: return
        val app = getApplication<Application>()
        val newZones = aiAdvisor.toDomainZones(analysis)
        if (newZones.isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            val recommendedMix = aiAdvisor.parseRecommendedGlycol(analysis.recommendedGlycol)
            dao.upsertProject(
                activeProj.copy(
                    glycolMix = recommendedMix.name,
                    updatedAtMs = System.currentTimeMillis(),
                ),
            )
            val baseOrder = uiState.value.zones.size
            dao.upsertZones(
                newZones.mapIndexed { idx, z ->
                    ZoneEntity.fromDomain(activeProj.id, z, baseOrder + idx)
                },
            )
            savedStateHandle["selected_zone_id"] = newZones.first().id
            savedStateHandle["active_sheet_kind"] = "NONE"
            activeSheetFlow.value = InspectorSheet.None
            ManifoldGlanceWidget.refreshAll(app)
            _events.emit(DeckEvent.ToastMessage(app.getString(R.string.ai_applied_toast)))
        }
    }

    fun purchasePlan(activity: Activity, productId: String) {
        billingManager.launchPurchaseFlow(activity, productId)
    }

    fun restorePurchases() {
        billingManager.restorePurchases()
    }

    fun setProPreviewEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setProPreviewEnabled(enabled)
        }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setUseDynamicColor(enabled)
        }
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            val res = cloudSyncRepo.signInWithGoogle(activityContext)
            res.onFailure { err ->
                _events.emit(DeckEvent.ToastMessage(err.localizedMessage ?: "Sign-in unavailable"))
            }.onSuccess {
                prefs.setCloudSyncEnabled(true)
                syncNow()
            }
        }
    }

    fun syncNow() {
        val state = uiState.value
        val activeProj = state.activeProject ?: return
        viewModelScope.launch {
            val backupJson = CutListExporter.toBackupJson(
                projectName = activeProj.name,
                glycolMix = state.manifoldSummary.glycolMix,
                maxLoopCapFt = activeProj.maxLoopCapFt,
                zones = state.zones,
            )
            val res = cloudSyncRepo.syncProject(
                SyncProjectPayload(
                    projectId = activeProj.id,
                    projectName = activeProj.name,
                    glycolMix = state.manifoldSummary.glycolMix,
                    maxLoopCapFt = activeProj.maxLoopCapFt,
                    zones = state.zones,
                    backupJson = backupJson,
                ),
            )
            res.onSuccess { ts ->
                prefs.setLastSyncEpochMs(ts)
            }.onFailure { err ->
                _events.emit(DeckEvent.ToastMessage(err.localizedMessage ?: "Sync skipped"))
            }
        }
    }

    fun signOut() {
        cloudSyncRepo.signOut()
        viewModelScope.launch {
            prefs.setCloudSyncEnabled(false)
        }
    }

    fun handleShortcutAction(action: String?) {
        when (action) {
            "com.northfield.hydroloop.ACTION_LOOP_CANVAS" -> setCanvasMode(CanvasStageMode.SERPENTINE_GRID)
            "com.northfield.hydroloop.ACTION_MANIFOLD_DIALS" -> setCanvasMode(CanvasStageMode.MANIFOLD_DIALS)
            "com.northfield.hydroloop.ACTION_CUT_LIST" -> openSheet(InspectorSheet.CutList)
        }
    }

    override fun onCleared() {
        billingManager.endConnection()
        super.onCleared()
    }

    private fun sheetToKind(sheet: InspectorSheet): String = when (sheet) {
        InspectorSheet.CutList -> "CUT_LIST"
        InspectorSheet.ProjectsAndGlycol -> "PROJECTS"
        InspectorSheet.AiAdvisor -> "AI_ADVISOR"
        InspectorSheet.ProAndSync -> "PRO_SYNC"
        else -> "NONE"
    }

    private fun restoreSheet(kind: String?): InspectorSheet = when (kind) {
        "CUT_LIST" -> InspectorSheet.CutList
        "PROJECTS" -> InspectorSheet.ProjectsAndGlycol
        "AI_ADVISOR" -> InspectorSheet.AiAdvisor
        "PRO_SYNC" -> InspectorSheet.ProAndSync
        else -> InspectorSheet.None
    }
}
