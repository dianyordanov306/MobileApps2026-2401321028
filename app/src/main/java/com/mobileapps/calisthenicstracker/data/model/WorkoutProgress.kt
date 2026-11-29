package com.mobileapps.calisthenicstracker.data.model

import kotlin.math.roundToInt

/** Чиста логика за изчисление на прогрес (лесна за unit тестване). */
object WorkoutProgress {

    const val PLANNED_SETS = 5

    fun exercisePercent(completedSets: Int): Int =
        ((completedSets.coerceAtLeast(0) * 100) / PLANNED_SETS).coerceIn(0, 100)

    fun overallPercent(completedSets: List<Int>): Int {
        if (completedSets.isEmpty()) return 0
        return completedSets.map { exercisePercent(it) }.average().roundToInt()
    }
}
