package com.bksd.mono.water.domain

const val MIN_AMOUNT_ML = 50
const val MAX_AMOUNT_ML = 500
const val AMOUNT_STEP_ML = 50
const val DEFAULT_AMOUNT_ML = 250
const val RESET_STOP_ML = 0

fun coerceAmount(amountMl: Int): Int {
    val stepped = (amountMl + AMOUNT_STEP_ML / 2) / AMOUNT_STEP_ML * AMOUNT_STEP_ML
    return stepped.coerceIn(MIN_AMOUNT_ML, MAX_AMOUNT_ML)
}

fun formatAmount(amountMl: Int): String = amountMl.toString()
