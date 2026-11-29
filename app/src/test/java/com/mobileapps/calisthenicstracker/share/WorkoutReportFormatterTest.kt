package com.mobileapps.calisthenicstracker.share

import com.mobileapps.calisthenicstracker.data.model.ExerciseCategory
import com.mobileapps.calisthenicstracker.testExercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class WorkoutReportFormatterTest {

    @Test
    fun formatDaily_containsHeaderOverallProgressAndLines() {
        val report = WorkoutReportFormatter.formatDaily(
            listOf(
                testExercise(id = 1, name = "Push-ups", category = ExerciseCategory.PUSH, sets = 5),
                testExercise(id = 2, name = "Pull-ups", category = ExerciseCategory.PULL, sets = 0)
            ),
            dateLabel = "01 Jan 2026"
        )

        val expected = listOf(
            "Calisthenics Tracker - Workout report",
            "Date: 01 Jan 2026",
            "Overall progress: 50%",
            "",
            "- Push-ups [Push]: 10 reps, sets 5/5, level 1 (100%)",
            "- Pull-ups [Pull]: 10 reps, sets 0/5, level 1 (0%)"
        ).joinToString("\n")

        assertEquals(expected, report)
    }

    @Test
    fun formatExercise_timedExerciseWithNotes() {
        val report = WorkoutReportFormatter.formatExercise(
            testExercise(
                name = "Handstand",
                category = ExerciseCategory.SKILL,
                sets = 1,
                isTimed = true,
                notes = "Wall first"
            )
        )

        val expected = listOf(
            "Calisthenics Tracker - Handstand",
            "Category: Skill",
            "Target: 10 sec",
            "Sets: 1/5",
            "Level: 1",
            "Progress: 20%",
            "Notes: Wall first"
        ).joinToString("\n")

        assertEquals(expected, report)
    }

    @Test
    fun formatExercise_withoutNotes_omitsNotesLine() {
        val report = WorkoutReportFormatter.formatExercise(testExercise(notes = ""))
        assertFalse(report.contains("Notes:"))
    }
}
