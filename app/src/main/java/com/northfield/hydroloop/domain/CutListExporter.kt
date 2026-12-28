package com.northfield.hydroloop.domain

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object CutListExporter {

    private const val MAX_BACKUP_BYTES = 512_000
    private const val MAX_IMPORT_ZONES = 64
    private const val PAGE_WIDTH_PT = 612
    private const val PAGE_HEIGHT_PT = 792

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    private val formulaTriggerChars = setOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCsvCell(raw: String): String {
        val normalized = raw.replace("\r\n", " ").replace('\n', ' ')
        val safe = if (normalized.isNotEmpty() && normalized[0] in formulaTriggerChars) {
            "'$normalized"
        } else {
            normalized
        }
        val doubledQuotes = safe.replace("\"", "\"\"")
        return "\"$doubledQuotes\""
    }

    fun toCsv(summary: ManifoldSummary): String {
        val sb = StringBuilder()
        sb.appendLine("Port,Zone,HeatedFt,LeaderFt,TotalFt,AreaSqFt,BTUhr,GPM,HeadFt,ValveTurns,ExceedsCap")
        for (zone in summary.zoneResults) {
            for (loop in zone.loops) {
                val row = listOf(
                    loop.portNumber.toString(),
                    escapeCsvCell(loop.zoneName),
                    formatNum(loop.heatedLengthFt, 1),
                    formatNum(loop.leaderLengthFt, 1),
                    formatNum(loop.totalLengthFt, 1),
                    formatNum(loop.areaSqFt, 1),
                    formatNum(loop.btuPerHr, 0),
                    formatNum(loop.requiredGpm, 2),
                    formatNum(loop.headLossFt, 2),
                    formatNum(loop.valveTurns, 2),
                    if (loop.exceedsMaxLength) "YES" else "NO",
                ).joinToString(",")
                sb.appendLine(row)
            }
        }
        return sb.toString()
    }

    fun toPlainText(summary: ManifoldSummary): String {
        val sb = StringBuilder()
        sb.appendLine("HydroLoop Manifold Schedule — ${summary.projectName}")
        sb.appendLine(
            "Total: ${summary.totalPorts} ports | ${formatNum(summary.totalTubingFt, 0)} ft PEX | " +
                "${formatNum(summary.totalGpm, 2)} GPM | Critical Head: ${formatNum(summary.criticalHeadLossFt, 1)} ft",
        )
        sb.appendLine(
            "Order: ${summary.estimated300FtCoils}x 300ft coils (or ${summary.estimated1000FtSpools}x 1000ft spools)",
        )
        sb.appendLine("--------------------------------------------------")
        for (zone in summary.zoneResults) {
            for (loop in zone.loops) {
                sb.appendLine(
                    "Port #${loop.portNumber} [${loop.zoneName}] -> " +
                        "${formatNum(loop.totalLengthFt, 0)} ft | " +
                        "${formatNum(loop.requiredGpm, 2)} GPM | " +
                        "${formatNum(loop.headLossFt, 1)} ft hd | " +
                        "${formatNum(loop.valveTurns, 2)} turns",
                )
            }
        }
        return sb.toString().trimEnd()
    }

    fun toBackupJson(
        projectName: String,
        glycolMix: GlycolMix,
        maxLoopCapFt: Double,
        zones: List<ZoneInput>,
    ): String {
        val payload = ProjectBackupPayload(
            schemaVersion = 1,
            projectName = projectName,
            glycolMix = glycolMix,
            maxLoopCapFt = maxLoopCapFt,
            zones = zones.take(MAX_IMPORT_ZONES),
        )
        return json.encodeToString(ProjectBackupPayload.serializer(), payload)
    }

    fun parseBackupJson(rawBytes: ByteArray): Result<ProjectBackupPayload> {
        if (rawBytes.isEmpty() || rawBytes.size > MAX_BACKUP_BYTES) {
            return Result.failure(IllegalArgumentException("Backup size out of bounds"))
        }
        return runCatching {
            val decoded = json.decodeFromString(
                ProjectBackupPayload.serializer(),
                rawBytes.toString(Charsets.UTF_8),
            )
            require(decoded.projectName.isNotBlank()) { "Missing project name" }
            require(decoded.zones.isNotEmpty() && decoded.zones.size <= MAX_IMPORT_ZONES) {
                "Zone count out of bounds"
            }
            decoded.copy(
                projectName = decoded.projectName.trim().take(80),
                zones = decoded.zones.map { z ->
                    z.copy(
                        name = z.name.trim().ifBlank { "Zone" }.take(60),
                        lengthFt = z.lengthFt.coerceIn(2.0, 250.0),
                        widthFt = z.widthFt.coerceIn(2.0, 250.0),
                        targetBtuPerSqFt = z.targetBtuPerSqFt.coerceIn(5.0, 60.0),
                        deltaTF = z.deltaTF.coerceIn(5.0, 40.0),
                        leaderLengthFt = z.leaderLengthFt.coerceIn(0.0, 150.0),
                    )
                },
            )
        }
    }

    fun writePdfSchedule(summary: ManifoldSummary, outFile: File): Boolean {
        val doc = PdfDocument()
        return try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH_PT, PAGE_HEIGHT_PT, 1).create()
            val page = doc.startPage(pageInfo)
            drawSchedulePage(page.canvas, summary)
            doc.finishPage(page)
            outFile.parentFile?.mkdirs()
            FileOutputStream(outFile).use { stream ->
                doc.writeTo(stream)
            }
            true
        } catch (_: Exception) {
            false
        } finally {
            doc.close()
        }
    }

    private fun drawSchedulePage(canvas: Canvas, summary: ManifoldSummary) {
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(191, 54, 12)
            textSize = 18f
            isFakeBoldText = true
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(27, 29, 33)
            textSize = 11f
        }
        val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(40, 44, 52)
            textSize = 10f
        }
        val linePaint = Paint().apply {
            color = Color.rgb(200, 192, 178)
            strokeWidth = 1f
        }

        var y = 48f
        canvas.drawText("HydroLoop — Manifold Balancing Schedule", 36f, y, headerPaint)
        y += 22f
        canvas.drawText(
            "Project: ${summary.projectName} | Fluid: ${summary.glycolMix.percent}% Glycol | " +
                "Cap: ${formatNum(summary.maxLoopCapFt, 0)} ft",
            36f,
            y,
            bodyPaint,
        )
        y += 18f
        canvas.drawText(
            "Total Output: ${formatNum(summary.totalBtuPerHr, 0)} BTU/h | " +
                "Flow: ${formatNum(summary.totalGpm, 2)} GPM | " +
                "Critical Head: ${formatNum(summary.criticalHeadLossFt, 1)} ft | " +
                "PEX: ${formatNum(summary.totalTubingFt, 0)} ft (${summary.estimated300FtCoils}x 300ft coils)",
            36f,
            y,
            bodyPaint,
        )
        y += 14f
        canvas.drawLine(36f, y, PAGE_WIDTH_PT - 36f, y, linePaint)
        y += 18f
        canvas.drawText("Port | Zone | Loop Ft | GPM | Head (ft) | Valve Turns", 36f, y, bodyPaint)
        y += 8f
        canvas.drawLine(36f, y, PAGE_WIDTH_PT - 36f, y, linePaint)
        y += 16f

        for (zone in summary.zoneResults) {
            for (loop in zone.loops) {
                if (y > PAGE_HEIGHT_PT - 48f) break
                val line = "#${loop.portNumber}  | ${loop.zoneName.take(22)} | " +
                    "${formatNum(loop.totalLengthFt, 0)} ft | " +
                    "${formatNum(loop.requiredGpm, 2)} | " +
                    "${formatNum(loop.headLossFt, 1)} | " +
                    "${formatNum(loop.valveTurns, 2)} T"
                canvas.drawText(line, 36f, y, monoPaint)
                y += 16f
            }
        }
    }

    private fun formatNum(value: Double, decimals: Int): String =
        String.format(Locale.US, "%.${decimals}f", value)
}
