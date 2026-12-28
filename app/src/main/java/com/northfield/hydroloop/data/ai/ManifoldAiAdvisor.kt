package com.northfield.hydroloop.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.hydroloop.domain.FloorConstruction
import com.northfield.hydroloop.domain.FloorCovering
import com.northfield.hydroloop.domain.GlycolMix
import com.northfield.hydroloop.domain.TubingSpacing
import com.northfield.hydroloop.domain.ZoneInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class AiSuggestedZone(
    val name: String,
    val lengthFt: Double,
    val widthFt: Double,
    val floorCovering: String = "CERAMIC_TILE",
    val floorConstruction: String = "SLAB_ON_GRADE",
    val tubingSpacing: String = "SPACING_9_IN",
    val targetBtuPerSqFt: Double = 24.0,
    val deltaTF: Double = 15.0,
)

@Serializable
data class AiBalanceAnalysis(
    val headline: String,
    val advisoryNotes: String,
    val recommendedDeltaTF: Double = 15.0,
    val recommendedGlycol: String = "WATER_0",
    val suggestedZones: List<AiSuggestedZone> = emptyList(),
    val isLiveGemini: Boolean = false,
)

class ManifoldAiAdvisor(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun analyzeManifoldOrSketch(
        bitmap: Bitmap?,
        activeProjectName: String,
        currentZoneCount: Int,
    ): AiBalanceAnalysis = withContext(Dispatchers.IO) {
        val hasFirebase = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (!hasFirebase) {
            return@withContext offlinePreviewFallback(activeProjectName, currentZoneCount)
        }

        val prompt = buildString {
            append("You are an expert hydronic radiant floor HVAC engineer. ")
            append("Analyze this mechanical-room manifold or floorplan sketch for project '$activeProjectName'. ")
            append("Return strict JSON matching: ")
            append("""{"headline":"...","advisoryNotes":"...","recommendedDeltaTF":15.0,""")
            append(""""recommendedGlycol":"WATER_0|PROPYLENE_30|PROPYLENE_40|ETHYLENE_30",""")
            append(""""suggestedZones":[{"name":"...","lengthFt":18.0,"widthFt":14.0,""")
            append(""""floorCovering":"CERAMIC_TILE|LUXURY_VINYL|ENGINEERED_WOOD|SOLID_HARDWOOD|CARPET_PAD",""")
            append(""""floorConstruction":"SLAB_ON_GRADE|THIN_POUR_GYPCRETE|JOIST_STAPLE_UP",""")
            append(""""tubingSpacing":"SPACING_6_IN|SPACING_9_IN|SPACING_12_IN",""")
            append(""""targetBtuPerSqFt":24.0,"deltaTF":15.0}]}""")
        }

        runCatching {
            val model = Firebase.ai.generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                },
            )
            val response = if (bitmap != null) {
                model.generateContent(
                    content {
                        image(bitmap)
                        text(prompt)
                    },
                )
            } else {
                model.generateContent(prompt)
            }
            val rawText = response.text?.trim().orEmpty()
            val cleaned = rawText.removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
            val parsed = json.decodeFromString(AiBalanceAnalysis.serializer(), cleaned)
            parsed.copy(isLiveGemini = true)
        }.getOrElse {
            offlinePreviewFallback(activeProjectName, currentZoneCount)
        }
    }

    fun toDomainZones(analysis: AiBalanceAnalysis): List<ZoneInput> {
        return analysis.suggestedZones.take(8).mapIndexed { index, item ->
            ZoneInput(
                id = "ai_zone_${System.currentTimeMillis()}_$index",
                name = item.name.take(48).ifBlank { "AI Zone ${index + 1}" },
                lengthFt = item.lengthFt.coerceIn(4.0, 120.0),
                widthFt = item.widthFt.coerceIn(4.0, 120.0),
                targetBtuPerSqFt = item.targetBtuPerSqFt.coerceIn(10.0, 45.0),
                floorConstruction = runCatching { FloorConstruction.valueOf(item.floorConstruction) }
                    .getOrDefault(FloorConstruction.SLAB_ON_GRADE),
                floorCovering = runCatching { FloorCovering.valueOf(item.floorCovering) }
                    .getOrDefault(FloorCovering.CERAMIC_TILE),
                tubingSpacing = runCatching { TubingSpacing.valueOf(item.tubingSpacing) }
                    .getOrDefault(TubingSpacing.SPACING_9_IN),
                deltaTF = item.deltaTF.coerceIn(8.0, 25.0),
            )
        }
    }

    fun parseRecommendedGlycol(raw: String): GlycolMix =
        runCatching { GlycolMix.valueOf(raw) }.getOrDefault(GlycolMix.WATER_0)

    private fun offlinePreviewFallback(projectName: String, currentZoneCount: Int): AiBalanceAnalysis {
        return AiBalanceAnalysis(
            headline = "3-Zone Manifold & Hardwood/Tile Balance Plan ($projectName)",
            advisoryNotes = "Detected $currentZoneCount active zone(s). Recommended 6\" OC perimeter spacing " +
                "for tile bath/entry (R-0.2) and 9\" OC at 15°F ΔT for engineered hardwood living areas (R-0.8) " +
                "to prevent floor surface over-temperature.",
            recommendedDeltaTF = 15.0,
            recommendedGlycol = GlycolMix.PROPYLENE_30.name,
            suggestedZones = listOf(
                AiSuggestedZone(
                    name = "Great Room Hardwood",
                    lengthFt = 22.0,
                    widthFt = 16.0,
                    floorCovering = FloorCovering.ENGINEERED_WOOD.name,
                    floorConstruction = FloorConstruction.SLAB_ON_GRADE.name,
                    tubingSpacing = TubingSpacing.SPACING_9_IN.name,
                    targetBtuPerSqFt = 22.0,
                    deltaTF = 15.0,
                ),
                AiSuggestedZone(
                    name = "Master Tile Bath",
                    lengthFt = 14.0,
                    widthFt = 10.0,
                    floorCovering = FloorCovering.CERAMIC_TILE.name,
                    floorConstruction = FloorConstruction.THIN_POUR_GYPCRETE.name,
                    tubingSpacing = TubingSpacing.SPACING_6_IN.name,
                    targetBtuPerSqFt = 28.0,
                    deltaTF = 12.0,
                ),
            ),
            isLiveGemini = false,
        )
    }
}
