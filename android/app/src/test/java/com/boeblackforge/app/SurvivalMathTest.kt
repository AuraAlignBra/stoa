package com.boeblackforge.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SurvivalMathTest {
    @Test fun calculatesContributionAndMargin() {
        assertEquals(950.0, SurvivalMath.contribution(1200.0, 250.0), 0.0001)
        assertEquals(79.1666667, SurvivalMath.marginPercent(1200.0, 250.0)!!, 0.0001)
    }

    @Test fun breakEvenRoundsUpToWholeSales() {
        assertEquals(6, SurvivalMath.breakEvenUnits(1200.0, 250.0, 5000.0))
        assertEquals(0, SurvivalMath.breakEvenUnits(1200.0, 250.0, 0.0))
    }

    @Test fun lossMakingOfferHasNoBreakEven() {
        assertEquals(-50.0, SurvivalMath.contribution(200.0, 250.0), 0.0001)
        assertNull(SurvivalMath.breakEvenUnits(200.0, 250.0, 5000.0))
        assertEquals(-25.0, SurvivalMath.marginPercent(200.0, 250.0)!!, 0.0001)
    }

    @Test fun invalidNumbersAreRejected() {
        assertNull(SurvivalMath.breakEvenUnits(Double.NaN, 20.0, 100.0))
        assertNull(SurvivalMath.breakEvenUnits(100.0, 20.0, Double.POSITIVE_INFINITY))
        assertNull(SurvivalMath.marginPercent(0.0, 10.0))
    }
}
