package com.northfield.hydroloop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.hydroloop.R
import com.northfield.hydroloop.domain.AppTier
import com.northfield.hydroloop.domain.ZoneCalculationResult
import com.northfield.hydroloop.ui.components.ManifoldDialsCard
import com.northfield.hydroloop.ui.components.SerpentinePexCanvasCard
import com.northfield.hydroloop.ui.sheets.HydroLoopInspectorSheetHost
import com.northfield.hydroloop.ui.theme.HydroLoopNumericStyle
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun HydroLoopDeckScreen(
    viewModel: HydroLoopViewModel,
    onShareText: (String, String) -> Unit,
    onShareFile: (android.net.Uri, String, String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is DeckEvent.ShareText -> onShareText(event.text, event.subject)
                is DeckEvent.ShareFile -> onShareFile(event.uri, event.mimeType, event.title)
                is DeckEvent.ToastMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                NordicDeckHeader(
                    projectName = state.manifoldSummary.projectName.ifBlank {
                        stringResource(R.string.app_name)
                    },
                    tier = state.activeTier,
                    isPreview = state.preferences.isProPreviewEnabled,
                    onOpenProjects = { viewModel.openSheet(InspectorSheet.ProjectsAndGlycol) },
                    onOpenProAndSync = { viewModel.openSheet(InspectorSheet.ProAndSync) },
                )
            },
            bottomBar = {
                InspectorActionDock(
                    onAddZone = { viewModel.openSheet(InspectorSheet.ZoneEditor(zone = null, isNew = true)) },
                    onOpenCutList = { viewModel.openSheet(InspectorSheet.CutList) },
                    onOpenProjects = { viewModel.openSheet(InspectorSheet.ProjectsAndGlycol) },
                    onOpenAi = { viewModel.openSheet(InspectorSheet.AiAdvisor) },
                )
            },
        ) { innerPadding ->
            DeckBodyList(
                state = state,
                innerPadding = innerPadding,
                viewModel = viewModel,
            )
        }

        HydroLoopInspectorSheetHost(state = state, viewModel = viewModel)
    }
}

@Composable
private fun DeckBodyList(
    state: HydroLoopUiState,
    innerPadding: PaddingValues,
    viewModel: HydroLoopViewModel,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "mode_toggle") {
            CanvasModeToggleRow(
                activeMode = state.canvasMode,
                onSelectMode = { viewModel.setCanvasMode(it) },
            )
        }

        item(key = "canvas_stage") {
            if (state.canvasMode == CanvasStageMode.SERPENTINE_GRID) {
                SerpentinePexCanvasCard(
                    zoneResult = state.selectedZoneResult,
                    maxLoopCapFt = state.manifoldSummary.maxLoopCapFt,
                    onSpacingChanged = { viewModel.updateActiveZoneSpacing(it) },
                )
            } else {
                ManifoldDialsCard(summary = state.manifoldSummary)
            }
        }

        item(key = "telemetry_strip") {
            HydraulicTelemetryStrip(state = state)
        }

        item(key = "zones_heading") {
            ZonesDeckHeader(
                zoneCount = state.zones.size,
                onAddZone = { viewModel.openSheet(InspectorSheet.ZoneEditor(zone = null, isNew = true)) },
            )
        }

        items(items = state.manifoldSummary.zoneResults, key = { it.zoneId }) { zoneResult ->
            val rawZone = state.zones.firstOrNull { it.id == zoneResult.zoneId }
            ZonePortDeckCard(
                zoneResult = zoneResult,
                isSelected = zoneResult.zoneId == state.selectedZoneId,
                onSelect = { viewModel.selectZone(zoneResult.zoneId) },
                onInspect = {
                    if (rawZone != null) {
                        viewModel.openSheet(InspectorSheet.ZoneEditor(zone = rawZone, isNew = false))
                    }
                },
            )
        }
    }
}

@Composable
private fun CanvasModeToggleRow(
    activeMode: CanvasStageMode,
    onSelectMode: (CanvasStageMode) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = activeMode == CanvasStageMode.SERPENTINE_GRID,
            onClick = { onSelectMode(CanvasStageMode.SERPENTINE_GRID) },
            label = {
                Text(
                    text = stringResource(R.string.mode_serpentine_grid),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_mode_grid"),
        )
        FilterChip(
            selected = activeMode == CanvasStageMode.MANIFOLD_DIALS,
            onClick = { onSelectMode(CanvasStageMode.MANIFOLD_DIALS) },
            label = {
                Text(
                    text = stringResource(R.string.mode_manifold_dials),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_mode_dials"),
        )
    }
}

@Composable
private fun ZonesDeckHeader(
    zoneCount: Int,
    onAddZone: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.deck_zones_heading, zoneCount),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        FilledTonalButton(
            onClick = onAddZone,
            modifier = Modifier.heightIn(min = 48.dp).testTag("btn_add_zone_inline"),
        ) {
            Icon(Icons.Outlined.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_add_zone))
        }
    }
}

@Composable
private fun NordicDeckHeader(
    projectName: String,
    tier: AppTier,
    isPreview: Boolean,
    onOpenProjects: () -> Unit,
    onOpenProAndSync: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onOpenProjects)
                    .padding(vertical = 4.dp)
                    .testTag("btn_header_project"),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = projectName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val badgeText = when {
                    isPreview -> stringResource(R.string.tier_badge_preview)
                    tier == AppTier.PRO -> stringResource(R.string.tier_badge_pro)
                    else -> stringResource(R.string.tier_badge_free)
                }
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (tier == AppTier.PRO) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                        )
                        .clickable(onClick = onOpenProAndSync)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("badge_tier_status"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeText,
                        style = HydroLoopNumericStyle.copy(
                            fontSize = MaterialTheme.typography.labelMedium.fontSize,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = if (tier == AppTier.PRO) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
                IconButton(
                    onClick = onOpenProAndSync,
                    modifier = Modifier.testTag("btn_open_settings"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.action_pro_settings),
                    )
                }
            }
        }
    }
}

@Composable
private fun HydraulicTelemetryStrip(state: HydroLoopUiState) {
    val s = state.manifoldSummary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TelemetryChip(
            label = stringResource(R.string.metric_total_pex),
            value = stringResource(R.string.unit_ft_value, s.totalTubingFt),
            tag = "metric_total_pex",
        )
        TelemetryChip(
            label = stringResource(R.string.metric_flow),
            value = stringResource(R.string.unit_gpm_value, s.totalGpm),
            tag = "metric_total_gpm",
        )
        TelemetryChip(
            label = stringResource(R.string.metric_head_loss),
            value = stringResource(R.string.unit_head_value, s.criticalHeadLossFt),
            tag = "metric_critical_head",
        )
        TelemetryChip(
            label = stringResource(R.string.metric_loops),
            value = s.totalPorts.toString(),
            tag = "metric_total_ports",
        )
        TelemetryChip(
            label = stringResource(R.string.metric_btu),
            value = stringResource(R.string.unit_btu_value, s.totalBtuPerHr),
            tag = "metric_total_btu",
        )
    }
}

@Composable
private fun TelemetryChip(
    label: String,
    value: String,
    tag: String,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(tag),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = HydroLoopNumericStyle.copy(
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.titleSmall.fontSize,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ZonePortDeckCard(
    zoneResult: ZoneCalculationResult,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onInspect: () -> Unit,
) {
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
            )
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .padding(14.dp)
            .testTag("zone_card_${zoneResult.zoneId}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = zoneResult.zoneName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(
                        R.string.zone_card_summary,
                        zoneResult.lengthFt,
                        zoneResult.widthFt,
                        zoneResult.loopCount,
                        zoneResult.totalGpm,
                    ),
                    style = HydroLoopNumericStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = onInspect,
                modifier = Modifier.heightIn(min = 48.dp).testTag("btn_inspect_${zoneResult.zoneId}"),
            ) {
                Text(stringResource(R.string.unit_ft_value, zoneResult.totalTubingFt))
            }
        }
        if (zoneResult.exceedsSafeFlux) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(
                    R.string.zone_max_flux_warning,
                    zoneResult.effectiveBtuPerHr / zoneResult.areaSqFt,
                    zoneResult.maxSafeBtuPerSqFt,
                    zoneResult.zoneName,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun InspectorActionDock(
    onAddZone: () -> Unit,
    onOpenCutList: () -> Unit,
    onOpenProjects: () -> Unit,
    onOpenAi: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DockPillButton(
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                label = stringResource(R.string.action_add_zone),
                tag = "dock_add_zone",
                onClick = onAddZone,
                modifier = Modifier.weight(1f),
            )
            DockPillButton(
                icon = { Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null) },
                label = stringResource(R.string.action_cut_list),
                tag = "dock_cut_list",
                onClick = onOpenCutList,
                modifier = Modifier.weight(1f),
            )
            DockPillButton(
                icon = { Icon(Icons.Outlined.FolderCopy, contentDescription = null) },
                label = stringResource(R.string.action_projects),
                tag = "dock_projects",
                onClick = onOpenProjects,
                modifier = Modifier.weight(1f),
            )
            DockPillButton(
                icon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null) },
                label = stringResource(R.string.action_ai_advisor),
                tag = "dock_ai",
                onClick = onOpenAi,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DockPillButton(
    icon: @Composable () -> Unit,
    label: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        icon()
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
