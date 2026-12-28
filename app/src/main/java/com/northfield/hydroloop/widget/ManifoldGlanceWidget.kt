package com.northfield.hydroloop.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.hydroloop.MainActivity
import com.northfield.hydroloop.R
import com.northfield.hydroloop.data.db.HydronicDatabase
import com.northfield.hydroloop.data.prefs.AppPreferences
import com.northfield.hydroloop.domain.GlycolMix
import com.northfield.hydroloop.domain.HydronicCalculator
import com.northfield.hydroloop.domain.ManifoldSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class ManifoldWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ManifoldGlanceWidget()
}

class ManifoldGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val summary = loadActiveSummary(context)
        provideContent {
            GlanceTheme {
                ManifoldWidgetContent(context = context, summary = summary)
            }
        }
    }

    private suspend fun loadActiveSummary(context: Context): ManifoldSummary? = withContext(Dispatchers.IO) {
        val prefs = AppPreferences(context).getSnapshot()
        val dao = HydronicDatabase.getInstance(context).hydronicDao()
        val projects = dao.getAllProjects()
        val activeProject = projects.firstOrNull { it.id == prefs.activeProjectId } ?: projects.firstOrNull()
            ?: return@withContext null
        val zones = dao.getZonesForProject(activeProject.id).map { it.toDomain() }
        if (zones.isEmpty()) return@withContext null
        val glycol = runCatching { GlycolMix.valueOf(activeProject.glycolMix) }.getOrDefault(GlycolMix.WATER_0)
        HydronicCalculator.calculateManifold(
            projectName = activeProject.name,
            zones = zones,
            glycolMix = glycol,
            maxLoopCapFt = activeProject.maxLoopCapFt,
        )
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val ids = manager.getGlanceIds(ManifoldGlanceWidget::class.java)
                val widget = ManifoldGlanceWidget()
                ids.forEach { widget.update(context, it) }
            }
        }
    }
}

@Composable
private fun ManifoldWidgetContent(context: Context, summary: ManifoldSummary?) {
    val bg = ColorProvider(Color(0xFF16191D))
    val headerText = ColorProvider(Color(0xFFFF8A65))
    val primaryText = ColorProvider(Color(0xFFF3EFE8))
    val secondaryText = ColorProvider(Color(0xFFB8B3AA))
    val balancedText = ColorProvider(Color(0xFF66BB6A))

    val launchIntent = Intent(context, MainActivity::class.java).apply {
        action = "com.northfield.hydroloop.ACTION_MANIFOLD_DIALS"
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bg)
            .padding(12.dp)
            .clickable(actionStartActivity(launchIntent)),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = summary?.projectName ?: context.getString(R.string.widget_title),
                style = TextStyle(color = headerText, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                maxLines = 1,
            )
        }

        if (summary == null) {
            Spacer(modifier = GlanceModifier.height(8.dp))
            Text(
                text = context.getString(R.string.widget_empty),
                style = TextStyle(color = secondaryText, fontSize = 12.sp),
            )
        } else {
            Text(
                text = context.getString(
                    R.string.widget_summary_line,
                    summary.totalPorts,
                    summary.totalGpm,
                    summary.totalBtuPerHr.toInt(),
                ),
                style = TextStyle(color = secondaryText, fontSize = 11.sp),
                maxLines = 1,
            )
            Spacer(modifier = GlanceModifier.height(6.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                Text(
                    text = context.getString(R.string.widget_port_col),
                    modifier = GlanceModifier.defaultWeight(),
                    style = TextStyle(color = secondaryText, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = context.getString(R.string.widget_gpm_col),
                    modifier = GlanceModifier.defaultWeight(),
                    style = TextStyle(color = secondaryText, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = context.getString(R.string.widget_turns_col),
                    modifier = GlanceModifier.defaultWeight(),
                    style = TextStyle(color = secondaryText, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                )
            }
            val rows = summary.zoneResults.flatMap { it.loops }.take(4)
            rows.forEach { loop ->
                Row(
                    modifier = GlanceModifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "#${loop.portNumber} ${loop.zoneName.take(9)}",
                        modifier = GlanceModifier.defaultWeight(),
                        style = TextStyle(color = primaryText, fontSize = 11.sp),
                        maxLines = 1,
                    )
                    Text(
                        text = String.format(Locale.US, "%.2f", loop.requiredGpm),
                        modifier = GlanceModifier.defaultWeight(),
                        style = TextStyle(color = primaryText, fontSize = 11.sp),
                        maxLines = 1,
                    )
                    Text(
                        text = String.format(Locale.US, "%.2f T", loop.valveTurns),
                        modifier = GlanceModifier.defaultWeight(),
                        style = TextStyle(color = balancedText, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
