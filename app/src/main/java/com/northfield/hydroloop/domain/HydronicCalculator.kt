package com.northfield.hydroloop.domain

import kotlin.math.ceil
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sqrt

object HydronicCalculator {

    private const val HAZEN_WILLIAMS_C = 150.0
    private const val BEND_ALLOWANCE_FACTOR = 1.05
    private const val MINOR_FITTING_FACTOR = 1.15
    private const val WATER_HEAT_CONSTANT = 500.0
    private const val VELOCITY_FACTOR = 0.4085
    private const val MIN_VALVE_TURNS = 0.5
    private const val MAX_VALVE_TURNS = 4.0

    private val loopPalette = listOf(
        0xFFD84315L, // Terracotta Copper
        0xFF2E7D32L, // Balanced Valve Green
        0xFF1565C0L, // Return Cobalt
        0xFFEF6C00L, // Radiant Amber
        0xFF00838FL, // Deep Teal
        0xFF6A1B9AL, // Manifold Plum
    )

    fun calculateZone(
        zone: ZoneInput,
        glycolMix: GlycolMix = GlycolMix.WATER_0,
        startingPortNumber: Int = 1,
        maxLoopCapFt: Double = 300.0,
    ): ZoneCalculationResult {
        val safeLength = zone.lengthFt.coerceIn(2.0, 250.0)
        val safeWidth = zone.widthFt.coerceIn(2.0, 250.0)
        val safeDeltaT = zone.deltaTF.coerceIn(5.0, 40.0)
        val safeLeader = zone.leaderLengthFt.coerceIn(0.0, 150.0)
        val safeCap = maxLoopCapFt.coerceIn(200.0, 400.0)

        val areaSqFt = safeLength * safeWidth
        val maxSafeFlux =
            (zone.floorConstruction.maxFluxBtuPerSqFt / (1.0 + zone.floorCovering.rValue * 0.22))
                .coerceIn(10.0, 38.0)
        val targetFlux = zone.targetBtuPerSqFt.coerceIn(5.0, 60.0)
        val exceedsSafeFlux = targetFlux > maxSafeFlux + 0.5

        val totalBtuPerHr = areaSqFt * targetFlux
        val heatedLengthFt = areaSqFt * (12.0 / zone.tubingSpacing.inches) * BEND_ALLOWANCE_FACTOR
        val usableCapFt = (safeCap - safeLeader).coerceAtLeast(35.0)
        val loopCount = ceil(heatedLengthFt / usableCapFt).toInt().coerceIn(1, 24)

        val heatedPerLoop = heatedLengthFt / loopCount
        val areaPerLoop = areaSqFt / loopCount
        val btuPerLoop = totalBtuPerHr / loopCount
        val totalLengthPerLoop = heatedPerLoop + safeLeader

        val loops = List(loopCount) { idx ->
            val portNumber = startingPortNumber + idx
            val gpm = btuPerLoop / (WATER_HEAT_CONSTANT * safeDeltaT * glycolMix.specificHeatFactor)
            val d = zone.pexSize.innerDiameterIn
            val velocityFps = (gpm * VELOCITY_FACTOR) / (d * d)
            val hfPer100 = 10.44 * 100.0 * (gpm / HAZEN_WILLIAMS_C).pow(1.852) / d.pow(4.8655)
            val headLossFt =
                (hfPer100 * (totalLengthPerLoop / 100.0)) *
                    MINOR_FITTING_FACTOR *
                    glycolMix.viscosityHeadMultiplier
            val color = loopPalette[(portNumber - 1) % loopPalette.size]

            LoopSegment(
                loopIndex = idx + 1,
                portNumber = portNumber,
                zoneName = zone.name,
                heatedLengthFt = heatedPerLoop,
                leaderLengthFt = safeLeader,
                totalLengthFt = totalLengthPerLoop,
                areaSqFt = areaPerLoop,
                btuPerHr = btuPerLoop,
                requiredGpm = gpm,
                velocityFps = velocityFps,
                headLossFt = headLossFt,
                valveTurns = MAX_VALVE_TURNS,
                exceedsMaxLength = totalLengthPerLoop > safeCap + 0.1,
                colorArgb = color,
            )
        }

        return ZoneCalculationResult(
            zoneId = zone.id,
            zoneName = zone.name,
            lengthFt = safeLength,
            widthFt = safeWidth,
            areaSqFt = areaSqFt,
            maxSafeBtuPerSqFt = maxSafeFlux,
            exceedsSafeFlux = exceedsSafeFlux,
            effectiveBtuPerHr = totalBtuPerHr,
            totalTubingFt = totalLengthPerLoop * loopCount,
            loopCount = loopCount,
            loops = loops,
            totalGpm = loops.sumOf { it.requiredGpm },
            criticalHeadLossFt = loops.maxOfOrNull { it.headLossFt } ?: 0.0,
            glycolDeratingFactor = glycolMix.specificHeatFactor,
            spacing = zone.tubingSpacing,
            pexSize = zone.pexSize,
        )
    }

    fun calculateManifold(
        projectName: String,
        zones: List<ZoneInput>,
        glycolMix: GlycolMix = GlycolMix.WATER_0,
        maxLoopCapFt: Double = 300.0,
    ): ManifoldSummary {
        var nextPort = 1
        val rawResults = zones.map { zone ->
            val res = calculateZone(
                zone = zone,
                glycolMix = glycolMix,
                startingPortNumber = nextPort,
                maxLoopCapFt = maxLoopCapFt,
            )
            nextPort += res.loopCount
            res
        }

        val criticalHead = rawResults.flatMap { it.loops }.maxOfOrNull { it.headLossFt } ?: 0.0
        val balancedResults = rawResults.map { zoneResult ->
            val balancedLoops = zoneResult.loops.map { loop ->
                val turns = calibrateValveTurns(loop.headLossFt, criticalHead)
                loop.copy(valveTurns = turns)
            }
            zoneResult.copy(loops = balancedLoops)
        }

        val allLoops = balancedResults.flatMap { it.loops }
        val totalTubingFt = allLoops.sumOf { it.totalLengthFt }

        return ManifoldSummary(
            projectName = projectName,
            glycolMix = glycolMix,
            maxLoopCapFt = maxLoopCapFt,
            totalAreaSqFt = balancedResults.sumOf { it.areaSqFt },
            totalBtuPerHr = balancedResults.sumOf { it.effectiveBtuPerHr },
            totalGpm = allLoops.sumOf { it.requiredGpm },
            criticalHeadLossFt = criticalHead,
            totalPorts = allLoops.size,
            totalTubingFt = totalTubingFt,
            estimated300FtCoils = if (totalTubingFt <= 0.0) 0 else ceil(totalTubingFt / 300.0).toInt(),
            estimated1000FtSpools = if (totalTubingFt <= 0.0) 0 else ceil(totalTubingFt / 1000.0).toInt(),
            anyLoopExceedsCap = allLoops.any { it.exceedsMaxLength },
            zoneResults = balancedResults,
        )
    }

    fun calibrateValveTurns(loopHeadLossFt: Double, criticalHeadLossFt: Double): Double {
        if (criticalHeadLossFt <= 0.001 || loopHeadLossFt >= criticalHeadLossFt - 0.001) {
            return MAX_VALVE_TURNS
        }
        val ratio = (loopHeadLossFt / criticalHeadLossFt).coerceIn(0.04, 1.0)
        val rawTurns = MIN_VALVE_TURNS + (MAX_VALVE_TURNS - MIN_VALVE_TURNS) * sqrt(ratio)
        return (round(rawTurns * 4.0) / 4.0).coerceIn(MIN_VALVE_TURNS, MAX_VALVE_TURNS)
    }

    fun buildSpacingMatrix(
        zones: List<ZoneInput>,
        glycolMix: GlycolMix,
        maxLoopCapFt: Double,
    ): List<SpacingComparisonRow> {
        return TubingSpacing.entries.map { spacing ->
            val adjustedZones = zones.map { it.copy(tubingSpacing = spacing) }
            val summary = calculateManifold(
                projectName = "Matrix",
                zones = adjustedZones,
                glycolMix = glycolMix,
                maxLoopCapFt = maxLoopCapFt,
            )
            val materialCost = adjustedZones.zip(summary.zoneResults).sumOf { (input, res) ->
                res.totalTubingFt * input.pexSize.costPerFootUsd
            }
            SpacingComparisonRow(
                spacing = spacing,
                totalTubingFt = summary.totalTubingFt,
                loopCount = summary.totalPorts,
                criticalHeadLossFt = summary.criticalHeadLossFt,
                estimatedMaterialUsd = materialCost,
            )
        }
    }
}
