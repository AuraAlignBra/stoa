package com.boeblackforge.app

import kotlin.math.ceil

/** Pure ZAR unit-economics calculations shared by UI and tests. */
object SurvivalMath {
    fun contribution(price: Double, variableCost: Double): Double = price - variableCost

    fun marginPercent(price: Double, variableCost: Double): Double? {
        if (price <= 0.0 || !price.isFinite() || !variableCost.isFinite()) return null
        return contribution(price, variableCost) / price * 100.0
    }

    fun breakEvenUnits(price: Double, variableCost: Double, fixedCosts: Double): Int? {
        if (!price.isFinite() || !variableCost.isFinite() || !fixedCosts.isFinite() || fixedCosts < 0.0) return null
        val contribution = contribution(price, variableCost)
        if (contribution <= 0.0) return null
        val units = ceil(fixedCosts / contribution)
        if (!units.isFinite() || units > Int.MAX_VALUE) return null
        return units.toInt()
    }
}
