package com.mobileapps.calisthenicstracker.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutProgressTest {

    @Test
    fun exercisePercent_scalesWithCompletedSets() {
        assertEquals(0, WorkoutProgress.exercisePercent(0))
        assertEquals(20, WorkoutProgress.exercisePercent(1))
        assertEquals(60, WorkoutProgress.exercisePercent(3))
        assertEquals(100, WorkoutProgress.exercisePercent(WorkoutProgress.PLANNED_SETS))
    }

    @Test
    fun exercisePercent_isClampedToValidRange() {
        assertEquals(100, WorkoutProgress.exercisePercent(99))
        assertEquals(0, WorkoutProgress.exercisePercent(-3))
    }

    @Test
    fun overallPercent_ofEmptyList_isZero() {
        assertEquals(0, WorkoutProgress.overallPercent(emptyList()))
    }

    @Test
    fun overallPercent_isAverageOfExercisePercents() {
        assertEquals(50, WorkoutProgress.overallPercent(listOf(5, 0)))
        assertEquals(33, WorkoutProgress.overallPercent(listOf(1, 2, 2)))
        assertEquals(100, WorkoutProgress.overallPercent(listOf(5, 5, 5)))
    }
}
