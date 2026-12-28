package com.northfield.hydroloop.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HydronicCalculatorTest {

    @Test
    fun `splits large slab zone automatically under 300 ft cap`() {
        val zone = ZoneInput(
            id = "z1",
            name = "Main Slab",
            lengthFt = 30.0,
            widthFt = 20.0,
            tubingSpacing = TubingSpacing.SPACING_6_IN,
            leaderLengthFt = 20.0,
        )
        val result = HydronicCalculator.calculateZone(
            zone = zone,
            glycolMix = GlycolMix.WATER_0,
            startingPortNumber = 1,
            maxLoopCapFt = 300.0,
        )

        // 600 sqft * 2 ft/sqft * 1.05 = 1260 ft heated -> usable 280 ft/loop => 5 loops
        assertEquals(5, result.loopCount)
        assertTrue(result.loops.all { it.totalLengthFt <= 300.0 })
        assertFalse(result.loops.any { it.exceedsMaxLength })
        assertEquals(listOf(1, 2, 3, 4, 5), result.loops.map { it.portNumber })
    }

    @Test
    fun `glycol derating increases required GPM flow`() {
        val zone = ZoneInput(
            id = "z_glycol",
            name = "Garage Apron",
            lengthFt = 20.0,
            widthFt = 20.0,
            targetBtuPerSqFt = 25.0,
            deltaTF = 15.0,
        )
        val water = HydronicCalculator.calculateZone(zone, GlycolMix.WATER_0)
        val pg40 = HydronicCalculator.calculateZone(zone, GlycolMix.PROPYLENE_40)

        assertTrue(pg40.totalGpm > water.totalGpm)
        assertEquals(water.totalGpm / 0.89, pg40.totalGpm, 0.01)
        assertTrue(pg40.criticalHeadLossFt > water.criticalHeadLossFt)
    }

    @Test
    fun `manifold balancing sets critical loop to 4 turns and throttles shorter loops`() {
        val zones = listOf(
            ZoneInput(
                id = "long_zone",
                name = "Great Room",
                lengthFt = 24.0,
                widthFt = 14.0,
                tubingSpacing = TubingSpacing.SPACING_9_IN,
                leaderLengthFt = 40.0,
            ),
            ZoneInput(
                id = "short_zone",
                name = "Powder Room",
                lengthFt = 8.0,
                widthFt = 6.0,
                tubingSpacing = TubingSpacing.SPACING_12_IN,
                leaderLengthFt = 10.0,
            ),
        )
        val summary = HydronicCalculator.calculateManifold("Residence", zones)
        val longTurns = summary.zoneResults[0].loops.first().valveTurns
        val shortTurns = summary.zoneResults[1].loops.first().valveTurns

        assertEquals(4.0, longTurns, 0.001)
        assertTrue(shortTurns < longTurns)
        assertTrue(shortTurns >= 0.5)
    }

    @Test
    fun `spacing matrix returns 6, 9, and 12 inch rows in descending length order`() {
        val zones = listOf(
            ZoneInput(id = "z1", name = "Living", lengthFt = 20.0, widthFt = 15.0),
        )
        val matrix = HydronicCalculator.buildSpacingMatrix(zones, GlycolMix.WATER_0, 300.0)
        assertEquals(3, matrix.size)
        assertTrue(matrix[0].totalTubingFt > matrix[1].totalTubingFt)
        assertTrue(matrix[1].totalTubingFt > matrix[2].totalTubingFt)
    }
}
