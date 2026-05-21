package com.hontarau.calculator

import kotlin.math.pow
import kotlin.math.roundToInt

fun calcCompoundInterest(
    principal: Double,
    rate: Double,
    years: Int,
    compoundsPerYear: Int
): List<Double> {
    val result = mutableListOf<Double>()
    val n = compoundsPerYear.toDouble()
    for (i in 0..years) {
        val amount = principal * (1.0 + rate / 100.0 / n).pow(n * i)
        result.add((amount * 100).roundToInt() / 100.0)
    }
    return result
}
