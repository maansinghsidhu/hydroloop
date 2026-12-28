package com.northfield.hydroloop.ui.sheets

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.hydroloop.R
import com.northfield.hydroloop.data.billing.BillingManager
import com.northfield.hydroloop.domain.AppTier
import com.northfield.hydroloop.domain.FloorConstruction
import com.northfield.hydroloop.domain.FloorCovering
import com.northfield.hydroloop.domain.GlycolMix
import com.northfield.hydroloop.domain.PexSize
import com.northfield.hydroloop.domain.TubingSpacing
import com.northfield.hydroloop.domain.ZoneInput
import com.northfield.hydroloop.ui.HydroLoopUiState
import com.northfield.hydroloop.ui.HydroLoopViewModel
import com.northfield.hydroloop.ui.InspectorSheet
import com.northfield.hydroloop.ui.theme.HydroLoopNumericStyle
import java.util.Locale
import java.util.UUID

private const val PRIVACY_URL = "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hydroloop"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun HydroLoopInspectorSheetHost(
    state: HydroLoopUiState,
    viewModel: HydroLoopViewModel,
) {
    val sheet = state.activeSheet
    if (sheet == InspectorSheet.None) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = { viewModel.closeSheet() },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            when (sheet) {
                is InspectorSheet.ZoneEditor -> ZoneEditorSheetContent(
                    initialZone = sheet.zone,
                    isNew = sheet.isNew,
                    maxLoopCapFt = state.manifoldSummary.maxLoopCapFt,
                    onUpdateCap = { viewModel.updateActiveProjectLoopCap(it) },
                    onSave = { z -> viewModel.saveZone(z, sheet.isNew) },
                    onDelete = { id -> viewModel.deleteZone(id) },
                )
                InspectorSheet.CutList -> CutListSheetContent(
                    state = state,
                    onShareText = { viewModel.sharePlainTextCutList() },
                    onExportCsv = { viewModel.exportCsvCutList() },
                    onExportPdf = { viewModel.exportBrandedPdf() },
                )
                InspectorSheet.ProjectsAndGlycol -> ProjectsAndGlycolSheetContent(
                    state = state,
                    viewModel = viewModel,
                )
                InspectorSheet.AiAdvisor -> AiAdvisorSheetContent(
                    state = state,
                    viewModel = viewModel,
                )
                InspectorSheet.ProAndSync -> ProAndSyncSheetContent(
                    state = state,
                    viewModel = viewModel,
                )
                InspectorSheet.None -> Unit
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ZoneEditorSheetContent(
    initialZone: ZoneInput?,
    isNew: Boolean,
    maxLoopCapFt: Double,
    onUpdateCap: (Double) -> Unit,
    onSave: (ZoneInput) -> Unit,
    onDelete: (String) -> Unit,
) {
    val base = rememberSaveable(initialZone?.id) {
        initialZone?.id ?: "zone_${UUID.randomUUID()}"
    }
    val seed = initialZone ?: ZoneInput(id = base, name = "", lengthFt = 20.0, widthFt = 14.0)
    var name by rememberSaveable(base) { mutableStateOf(seed.name) }
    var lengthText by rememberSaveable(base) { mutableStateOf(seed.lengthFt.toInt().toString()) }
    var widthText by rememberSaveable(base) { mutableStateOf(seed.widthFt.toInt().toString()) }
    var leaderText by rememberSaveable(base) { mutableStateOf(seed.leaderLengthFt.toInt().toString()) }
    var btuText by rememberSaveable(base) { mutableStateOf(seed.targetBtuPerSqFt.toInt().toString()) }
    var deltaTText by rememberSaveable(base) { mutableStateOf(seed.deltaTF.toInt().toString()) }
    var capText by rememberSaveable(base) { mutableStateOf(maxLoopCapFt.toInt().toString()) }
    var construction by rememberSaveable(base) { mutableStateOf(seed.floorConstruction) }
    var covering by rememberSaveable(base) { mutableStateOf(seed.floorCovering) }
    var spacing by rememberSaveable(base) { mutableStateOf(seed.tubingSpacing) }
    var pexSize by rememberSaveable(base) { mutableStateOf(seed.pexSize) }
    var validationError by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }

    Text(
        text = stringResource(if (isNew) R.string.sheet_zone_new_title else R.string.sheet_zone_title),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.testTag("sheet_zone_title"),
    )
    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text(stringResource(R.string.field_zone_name)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("input_zone_name"),
    )
    Spacer(modifier = Modifier.height(8.dp))

    ZoneDimensionFields(
        lengthText = lengthText,
        onLengthChange = { lengthText = it },
        widthText = widthText,
        onWidthChange = { widthText = it },
        leaderText = leaderText,
        onLeaderChange = { leaderText = it },
        btuText = btuText,
        onBtuChange = { btuText = it },
        deltaTText = deltaTText,
        onDeltaTChange = { deltaTText = it },
        capText = capText,
        onCapChange = { capText = it },
    )

    if (validationError) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.validation_positive_number),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }

    ZoneMaterialSelectors(
        spacing = spacing,
        onSpacingChange = { spacing = it },
        pexSize = pexSize,
        onPexSizeChange = { pexSize = it },
        construction = construction,
        onConstructionChange = { construction = it },
        covering = covering,
        onCoveringChange = { covering = it },
    )

    Spacer(modifier = Modifier.height(16.dp))
    ZoneSaveButtonRow(
        canDelete = !isNew && initialZone != null,
        onDeleteClick = { showDeleteConfirm = true },
        onSaveClick = {
            val len = lengthText.toDoubleOrNull() ?: 0.0
            val wid = widthText.toDoubleOrNull() ?: 0.0
            if (len <= 0.0 || wid <= 0.0) {
                validationError = true
            } else {
                validationError = false
                onUpdateCap((capText.toDoubleOrNull() ?: 300.0).coerceIn(250.0, 300.0))
                onSave(
                    ZoneInput(
                        id = base,
                        name = name.trim().ifBlank { "Zone ${len.toInt()}×${wid.toInt()}" },
                        lengthFt = len,
                        widthFt = wid,
                        targetBtuPerSqFt = (btuText.toDoubleOrNull() ?: 24.0).coerceIn(5.0, 60.0),
                        floorConstruction = construction,
                        floorCovering = covering,
                        tubingSpacing = spacing,
                        pexSize = pexSize,
                        deltaTF = (deltaTText.toDoubleOrNull() ?: 15.0).coerceIn(5.0, 40.0),
                        leaderLengthFt = (leaderText.toDoubleOrNull() ?: 20.0).coerceIn(0.0, 150.0),
                    ),
                )
            }
        },
    )

    if (showDeleteConfirm && initialZone != null) {
        ZoneDeleteConfirmDialog(
            zoneName = initialZone.name,
            onDismiss = { showDeleteConfirm = false },
            onConfirm = {
                showDeleteConfirm = false
                onDelete(initialZone.id)
            },
        )
    }
}

@Composable
private fun ZoneSaveButtonRow(
    canDelete: Boolean,
    onDeleteClick: () -> Unit,
    onSaveClick: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (canDelete) {
            OutlinedButton(
                onClick = onDeleteClick,
                modifier = Modifier.heightIn(min = 48.dp).testTag("btn_delete_zone"),
            ) {
                Text(stringResource(R.string.action_delete_zone), color = MaterialTheme.colorScheme.error)
            }
        }
        Button(
            onClick = onSaveClick,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_save_zone"),
        ) {
            Text(stringResource(R.string.action_save_zone))
        }
    }
}

@Composable
private fun ZoneDimensionFields(
    lengthText: String,
    onLengthChange: (String) -> Unit,
    widthText: String,
    onWidthChange: (String) -> Unit,
    leaderText: String,
    onLeaderChange: (String) -> Unit,
    btuText: String,
    onBtuChange: (String) -> Unit,
    deltaTText: String,
    onDeltaTChange: (String) -> Unit,
    capText: String,
    onCapChange: (String) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = lengthText,
            onValueChange = onLengthChange,
            label = { Text(stringResource(R.string.field_length_ft)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_zone_length"),
        )
        OutlinedTextField(
            value = widthText,
            onValueChange = onWidthChange,
            label = { Text(stringResource(R.string.field_width_ft)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_zone_width"),
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = leaderText,
            onValueChange = onLeaderChange,
            label = { Text(stringResource(R.string.field_leader_ft)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_zone_leader"),
        )
        OutlinedTextField(
            value = btuText,
            onValueChange = onBtuChange,
            label = { Text(stringResource(R.string.field_target_btu)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_zone_btu"),
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = deltaTText,
            onValueChange = onDeltaTChange,
            label = { Text(stringResource(R.string.field_delta_t)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_zone_deltat"),
        )
        OutlinedTextField(
            value = capText,
            onValueChange = onCapChange,
            label = { Text(stringResource(R.string.field_max_loop_ft)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_max_loop_cap"),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ZoneMaterialSelectors(
    spacing: TubingSpacing,
    onSpacingChange: (TubingSpacing) -> Unit,
    pexSize: PexSize,
    onPexSizeChange: (PexSize) -> Unit,
    construction: FloorConstruction,
    onConstructionChange: (FloorConstruction) -> Unit,
    covering: FloorCovering,
    onCoveringChange: (FloorCovering) -> Unit,
) {
    Spacer(modifier = Modifier.height(12.dp))
    Text(stringResource(R.string.label_tubing_spacing), style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TubingSpacing.entries.forEach { option ->
            val labelRes = when (option) {
                TubingSpacing.SPACING_6_IN -> R.string.spacing_6_in
                TubingSpacing.SPACING_9_IN -> R.string.spacing_9_in
                TubingSpacing.SPACING_12_IN -> R.string.spacing_12_in
            }
            FilterChip(
                selected = spacing == option,
                onClick = { onSpacingChange(option) },
                label = { Text(stringResource(labelRes)) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Text(stringResource(R.string.label_pex_size), style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PexSize.entries.forEach { option ->
            val labelRes = when (option) {
                PexSize.PEX_HALF_INCH -> R.string.pex_half_inch
                PexSize.PEX_FIVE_EIGHTHS -> R.string.pex_five_eighths
            }
            FilterChip(
                selected = pexSize == option,
                onClick = { onPexSizeChange(option) },
                label = { Text(stringResource(labelRes)) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Text(stringResource(R.string.label_floor_construction), style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FloorConstruction.entries.forEach { option ->
            val labelRes = when (option) {
                FloorConstruction.SLAB_ON_GRADE -> R.string.construction_slab
                FloorConstruction.THIN_POUR_GYPCRETE -> R.string.construction_thin_pour
                FloorConstruction.JOIST_STAPLE_UP -> R.string.construction_staple_up
            }
            FilterChip(
                selected = construction == option,
                onClick = { onConstructionChange(option) },
                label = { Text(stringResource(labelRes)) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Text(stringResource(R.string.label_floor_covering), style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FloorCovering.entries.forEach { option ->
            val labelRes = when (option) {
                FloorCovering.CERAMIC_TILE -> R.string.covering_tile
                FloorCovering.LUXURY_VINYL -> R.string.covering_lvp
                FloorCovering.ENGINEERED_WOOD -> R.string.covering_engineered_wood
                FloorCovering.SOLID_HARDWOOD -> R.string.covering_hardwood
                FloorCovering.CARPET_PAD -> R.string.covering_carpet
            }
            FilterChip(
                selected = covering == option,
                onClick = { onCoveringChange(option) },
                label = { Text(stringResource(labelRes)) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ZoneDeleteConfirmDialog(
    zoneName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.confirm_delete_title, zoneName),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = { Text(stringResource(R.string.confirm_delete_body)) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_delete"),
            ) {
                Text(stringResource(R.string.action_confirm_delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun CutListSheetContent(
    state: HydroLoopUiState,
    onShareText: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
) {
    val summary = state.manifoldSummary
    Text(
        text = stringResource(R.string.sheet_cutlist_title),
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.testTag("sheet_cutlist_title"),
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = stringResource(
            R.string.cutlist_coil_summary,
            summary.estimated300FtCoils,
            summary.estimated1000FtSpools,
        ),
        style = HydroLoopNumericStyle.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.height(12.dp))

    summary.zoneResults.flatMap { it.loops }.forEach { loop ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "#${loop.portNumber} · ${loop.zoneName}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "${String.format(Locale.US, "%.0f", loop.totalLengthFt)} ft · " +
                        "${String.format(Locale.US, "%.1f", loop.headLossFt)} ft hd",
                    style = HydroLoopNumericStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.unit_gpm_value, loop.requiredGpm),
                    style = HydroLoopNumericStyle.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = stringResource(R.string.unit_turns_value, loop.valveTurns),
                    style = HydroLoopNumericStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    }

    Spacer(modifier = Modifier.height(14.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = onShareText,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_share_text_cutlist"),
        ) {
            Text(stringResource(R.string.action_share_text))
        }
        OutlinedButton(
            onClick = onExportCsv,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_export_csv"),
        ) {
            Text(stringResource(R.string.action_export_csv))
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedButton(
        onClick = onExportPdf,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_export_pdf"),
    ) {
        Text(stringResource(R.string.action_export_pdf))
    }
}

@Composable
private fun ProjectsAndGlycolSheetContent(
    state: HydroLoopUiState,
    viewModel: HydroLoopViewModel,
) {
    var newProjectName by rememberSaveable { mutableStateOf("") }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) viewModel.importBackupJson(uri)
    }

    Text(
        text = stringResource(R.string.sheet_projects_title),
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.testTag("sheet_projects_title"),
    )
    Spacer(modifier = Modifier.height(10.dp))

    if (state.activeTier == AppTier.FREE) {
        Text(
            text = stringResource(R.string.pro_lock_multi_project),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(8.dp))
    }

    ProjectListSection(state = state, onSelectProject = { viewModel.selectProject(it) })

    Spacer(modifier = Modifier.height(10.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = newProjectName,
            onValueChange = { newProjectName = it },
            label = { Text(stringResource(R.string.field_project_name)) },
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_project_name"),
        )
        Button(
            onClick = {
                viewModel.createProject(newProjectName)
                newProjectName = ""
            },
            modifier = Modifier.heightIn(min = 48.dp).align(Alignment.CenterVertically).testTag("btn_create_project"),
        ) {
            Text(stringResource(R.string.action_create_project))
        }
    }

    GlycolAndMatrixSection(
        state = state,
        onSelectGlycol = { viewModel.updateActiveProjectGlycol(it) },
    )

    Spacer(modifier = Modifier.height(12.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
            onClick = { viewModel.exportBackupJson() },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.action_export_json))
        }
        OutlinedButton(
            onClick = { importLauncher.launch(arrayOf("application/json")) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.action_import_json))
        }
    }
}

@Composable
private fun ProjectListSection(
    state: HydroLoopUiState,
    onSelectProject: (String) -> Unit,
) {
    state.projects.forEach { proj ->
        val isActive = proj.id == state.activeProject?.id
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(vertical = 4.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isActive) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                )
                .clickable { onSelectProject(proj.id) }
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .testTag("project_item_${proj.id}"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = proj.name,
                style = MaterialTheme.typography.titleSmall,
                color = if (isActive) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            Text(
                text = "${proj.maxLoopCapFt.toInt()} ft",
                style = HydroLoopNumericStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GlycolAndMatrixSection(
    state: HydroLoopUiState,
    onSelectGlycol: (GlycolMix) -> Unit,
) {
    Spacer(modifier = Modifier.height(14.dp))
    Text(stringResource(R.string.label_active_glycol), style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GlycolMix.entries.forEach { mix ->
            val labelRes = when (mix) {
                GlycolMix.WATER_0 -> R.string.glycol_water
                GlycolMix.PROPYLENE_30 -> R.string.glycol_pg30
                GlycolMix.PROPYLENE_40 -> R.string.glycol_pg40
                GlycolMix.ETHYLENE_30 -> R.string.glycol_eg30
            }
            FilterChip(
                selected = state.manifoldSummary.glycolMix == mix,
                onClick = { onSelectGlycol(mix) },
                label = { Text(stringResource(labelRes)) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
    Text(stringResource(R.string.label_spacing_matrix), style = MaterialTheme.typography.titleSmall)
    Spacer(modifier = Modifier.height(6.dp))
    state.spacingMatrix.forEach { row ->
        val labelRes = when (row.spacing) {
            TubingSpacing.SPACING_6_IN -> R.string.spacing_6_in
            TubingSpacing.SPACING_9_IN -> R.string.spacing_9_in
            TubingSpacing.SPACING_12_IN -> R.string.spacing_12_in
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(labelRes),
                style = HydroLoopNumericStyle.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            Text(
                text = "${String.format(Locale.US, "%.0f", row.totalTubingFt)} ft · ${row.loopCount}L · " +
                    "$${String.format(Locale.US, "%.0f", row.estimatedMaterialUsd)}",
                style = HydroLoopNumericStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AiAdvisorSheetContent(
    state: HydroLoopUiState,
    viewModel: HydroLoopViewModel,
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.analyzePhotoUri(uri)
        }
    }

    Text(
        text = stringResource(R.string.sheet_ai_title),
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.testTag("sheet_ai_title"),
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = stringResource(R.string.sheet_ai_subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(12.dp))

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = {
                photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_pick_manifold_photo"),
        ) {
            Text(stringResource(R.string.action_pick_photo))
        }
        OutlinedButton(
            onClick = { viewModel.analyzePhotoUri(null) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_analyze_sample"),
        ) {
            Text(stringResource(R.string.action_analyze_sample))
        }
    }

    if (state.aiLoading) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator()
            Text(stringResource(R.string.ai_analyzing), style = MaterialTheme.typography.bodyMedium)
        }
    }

    val analysis = state.aiAnalysis
    if (analysis != null) {
        Spacer(modifier = Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(12.dp),
        ) {
            Column {
                Text(
                    text = stringResource(
                        if (analysis.isLiveGemini) R.string.ai_live_badge else R.string.ai_preview_badge,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(analysis.headline, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(analysis.advisoryNotes, style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { viewModel.applyAiSuggestedZones() },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_apply_ai_zones"),
                ) {
                    Text(stringResource(R.string.action_apply_ai_zones))
                }
            }
        }
    }
}

@Composable
private fun ProAndSyncSheetContent(
    state: HydroLoopUiState,
    viewModel: HydroLoopViewModel,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    Text(
        text = stringResource(R.string.sheet_pro_title),
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.testTag("sheet_pro_title"),
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = stringResource(R.string.pro_benefits_summary),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(12.dp))

    BillingOffersSection(
        state = state,
        onPurchase = { id -> if (activity != null) viewModel.purchasePlan(activity, id) },
        onRestore = { viewModel.restorePurchases() },
    )

    Spacer(modifier = Modifier.height(14.dp))
    HorizontalDivider()
    Spacer(modifier = Modifier.height(12.dp))

    CloudSyncSection(
        state = state,
        onSignIn = { viewModel.signInWithGoogle(context) },
        onSyncNow = { viewModel.syncNow() },
        onSignOut = { viewModel.signOut() },
    )

    Spacer(modifier = Modifier.height(14.dp))
    HorizontalDivider()
    Spacer(modifier = Modifier.height(12.dp))

    PreferencesSection(
        state = state,
        onDynamicColorChanged = { viewModel.setUseDynamicColor(it) },
        onProPreviewChanged = { viewModel.setProPreviewEnabled(it) },
        onOpenPrivacy = {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL)))
            }
        },
    )
}

@Composable
private fun BillingOffersSection(
    state: HydroLoopUiState,
    onPurchase: (String) -> Unit,
    onRestore: () -> Unit,
) {
    if (state.preferences.hasProAccess) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(12.dp),
        ) {
            Text(
                text = stringResource(R.string.pro_active_banner),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    }

    state.billing.offers.forEach { offer ->
        val titleRes = when (offer.productId) {
            BillingManager.SKU_MONTHLY -> R.string.plan_monthly_title
            BillingManager.SKU_YEARLY -> R.string.plan_yearly_title
            else -> R.string.plan_lifetime_title
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (offer.isBestValue) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                )
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(titleRes), style = MaterialTheme.typography.titleSmall)
                Text(
                    offer.formattedPrice,
                    style = HydroLoopNumericStyle.copy(fontWeight = FontWeight.Bold),
                    color = if (offer.isBestValue) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { onPurchase(offer.productId) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("btn_buy_${offer.productId}"),
            ) {
                Text(stringResource(R.string.action_subscribe))
            }
        }
    }

    state.billing.statusMessage?.let { msg ->
        Spacer(modifier = Modifier.height(6.dp))
        Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
    }

    Spacer(modifier = Modifier.height(6.dp))
    OutlinedButton(
        onClick = onRestore,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_restore_purchases"),
    ) {
        Text(stringResource(R.string.action_restore_purchases))
    }
}

@Composable
private fun CloudSyncSection(
    state: HydroLoopUiState,
    onSignIn: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
) {
    Text(stringResource(R.string.section_cloud_sync), style = MaterialTheme.typography.titleMedium)
    Spacer(modifier = Modifier.height(4.dp))
    if (state.cloudSync.signedInEmail == null) {
        Text(
            text = stringResource(R.string.sync_signed_out_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onSignIn,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_google_signin"),
        ) {
            Text(stringResource(R.string.action_sign_in_google))
        }
    } else {
        Text(
            text = stringResource(R.string.sync_status_signed_in, state.cloudSync.signedInEmail),
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onSyncNow,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_sync_now))
            }
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_sign_out))
            }
        }
    }
}

@Composable
private fun PreferencesSection(
    state: HydroLoopUiState,
    onDynamicColorChanged: (Boolean) -> Unit,
    onProPreviewChanged: (Boolean) -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    Text(stringResource(R.string.section_preferences), style = MaterialTheme.typography.titleMedium)

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.pref_dynamic_color),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = state.preferences.useDynamicColor,
            onCheckedChange = onDynamicColorChanged,
            modifier = Modifier.testTag("switch_dynamic_color"),
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.pref_pro_preview),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = state.preferences.isProPreviewEnabled,
            onCheckedChange = onProPreviewChanged,
            modifier = Modifier.testTag("switch_pro_preview"),
        )
    }

    TextButton(
        onClick = onOpenPrivacy,
        modifier = Modifier.heightIn(min = 48.dp),
    ) {
        Text(stringResource(R.string.action_privacy_policy))
    }
}
