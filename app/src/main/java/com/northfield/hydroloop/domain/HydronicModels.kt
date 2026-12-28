package com.northfield.hydroloop.domain

import kotlinx.serialization.Serializable

enum class AppTier {
    FREE,
    PRO,
}

@Serializable
enum class FloorConstruction(
    val maxFluxBtuPerSqFt: Double,
    val rValue: Double,
) {
    SLAB_ON_GRADE(maxFluxBtuPerSqFt = 35.0, rValue = 0.8),
    THIN_POUR_GYPCRETE(maxFluxBtuPerSqFt = 28.0, rValue = 1.2),
    JOIST_STAPLE_UP(maxFluxBtuPerSqFt = 22.0, rValue = 2.1),
}

@Serializable
enum class FloorCovering(
    val rValue: Double,
) {
    CERAMIC_TILE(rValue = 0.2),
    LUXURY_VINYL(rValue = 0.5),
    ENGINEERED_WOOD(rValue = 0.8),
    SOLID_HARDWOOD(rValue = 1.1),
    CARPET_PAD(rValue = 2.0),
}

@Serializable
enum class PexSize(
    val innerDiameterIn: Double,
    val nominalLabel: String,
    val costPerFootUsd: Double,
) {
    PEX_HALF_INCH(innerDiameterIn = 0.475, nominalLabel = "1/2\"", costPerFootUsd = 0.68),
    PEX_FIVE_EIGHTHS(innerDiameterIn = 0.574, nominalLabel = "5/8\"", costPerFootUsd = 0.94),
}

@Serializable
enum class TubingSpacing(
    val inches: Double,
) {
    SPACING_6_IN(inches = 6.0),
    SPACING_9_IN(inches = 9.0),
    SPACING_12_IN(inches = 12.0),
}

@Serializable
enum class GlycolMix(
    val percent: Int,
    val specificHeatFactor: Double,
    val viscosityHeadMultiplier: Double,
) {
    WATER_0(percent = 0, specificHeatFactor = 1.00, viscosityHeadMultiplier = 1.00),
    PROPYLENE_30(percent = 30, specificHeatFactor = 0.93, viscosityHeadMultiplier = 1.18),
    PROPYLENE_40(percent = 40, specificHeatFactor = 0.89, viscosityHeadMultiplier = 1.28),
    ETHYLENE_30(percent = 30, specificHeatFactor = 0.95, viscosityHeadMultiplier = 1.12),
}

@Serializable
data class ZoneInput(
    val id: String,
    val name: String,
    val lengthFt: Double,
    val widthFt: Double,
    val targetBtuPerSqFt: Double = 22.0,
    val floorConstruction: FloorConstruction = FloorConstruction.SLAB_ON_GRADE,
    val floorCovering: FloorCovering = FloorCovering.CERAMIC_TILE,
    val tubingSpacing: TubingSpacing = TubingSpacing.SPACING_9_IN,
    val pexSize: PexSize = PexSize.PEX_HALF_INCH,
    val deltaTF: Double = 15.0,
    val leaderLengthFt: Double = 20.0,
)

data class LoopSegment(
    val loopIndex: Int,
    val portNumber: Int,
    val zoneName: String,
    val heatedLengthFt: Double,
    val leaderLengthFt: Double,
    val totalLengthFt: Double,
    val areaSqFt: Double,
    val btuPerHr: Double,
    val requiredGpm: Double,
    val velocityFps: Double,
    val headLossFt: Double,
    val valveTurns: Double,
    val exceedsMaxLength: Boolean,
    val colorArgb: Long,
)

data class ZoneCalculationResult(
    val zoneId: String,
    val zoneName: String,
    val lengthFt: Double,
    val widthFt: Double,
    val areaSqFt: Double,
    val maxSafeBtuPerSqFt: Double,
    val exceedsSafeFlux: Boolean,
    val effectiveBtuPerHr: Double,
    val totalTubingFt: Double,
    val loopCount: Int,
    val loops: List<LoopSegment>,
    val totalGpm: Double,
    val criticalHeadLossFt: Double,
    val glycolDeratingFactor: Double,
    val spacing: TubingSpacing,
    val pexSize: PexSize,
)

data class ManifoldSummary(
    val projectName: String,
    val glycolMix: GlycolMix,
    val maxLoopCapFt: Double,
    val totalAreaSqFt: Double,
    val totalBtuPerHr: Double,
    val totalGpm: Double,
    val criticalHeadLossFt: Double,
    val totalPorts: Int,
    val totalTubingFt: Double,
    val estimated300FtCoils: Int,
    val estimated1000FtSpools: Int,
    val anyLoopExceedsCap: Boolean,
    val zoneResults: List<ZoneCalculationResult>,
)

data class SpacingComparisonRow(
    val spacing: TubingSpacing,
    val totalTubingFt: Double,
    val loopCount: Int,
    val criticalHeadLossFt: Double,
    val estimatedMaterialUsd: Double,
)

@Serializable
data class ProjectBackupPayload(
    val schemaVersion: Int = 1,
    val projectName: String,
    val glycolMix: GlycolMix = GlycolMix.WATER_0,
    val maxLoopCapFt: Double = 300.0,
    val zones: List<ZoneInput>,
)
