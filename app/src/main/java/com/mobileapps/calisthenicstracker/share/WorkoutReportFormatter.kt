package com.mobileapps.calisthenicstracker.share

import com.mobileapps.calisthenicstracker.data.local.CalisthenicsExerciseEntity
import com.mobileapps.calisthenicstracker.data.model.WorkoutProgress

/** Чиста логика (без Android зависимост) за форматиране на отчет за споделяне. */
object WorkoutReportFormatter {

    fun formatDaily(exercises: List<CalisthenicsExerciseEntity>, dateLabel: String): String {
        val overall = WorkoutProgress.overallPercent(exercises.map { it.completedSets })
        return buildString {
            appendLine("Calisthenics Tracker - Workout report")
            appendLine("Date: $dateLabel")
            appendLine("Overall progress: $overall%")
            appendLine()
            exercises.forEach { appendLine(formatLine(it)) }
        }.trimEnd()
    }

    fun formatExercise(exercise: CalisthenicsExerciseEntity): String = buildString {
        appendLine("Calisthenics Tracker - ${exercise.name}")
        appendLine("Category: ${exercise.category.label}")
        appendLine("Target: ${targetText(exercise)}")
        appendLine("Sets: ${exercise.completedSets}/${WorkoutProgress.PLANNED_SETS}")
        appendLine("Level: ${exercise.skillLevel}")
        appendLine("Progress: ${exercise.progressPercent()}%")
        if (exercise.notes.isNotBlank()) {
            appendLine("Notes: ${exercise.notes}")
        }
    }.trimEnd()

    private fun formatLine(exercise: CalisthenicsExerciseEntity): String =
        "- ${exercise.name} [${exercise.category.label}]: ${targetText(exercise)}, " +
            "sets ${exercise.completedSets}/${WorkoutProgress.PLANNED_SETS}, " +
            "level ${exercise.skillLevel} (${exercise.progressPercent()}%)"

    private fun targetText(exercise: CalisthenicsExerciseEntity): String =
        if (exercise.isTimed) {
            "${exercise.targetRepsOrSeconds} sec"
        } else {
            "${exercise.targetRepsOrSeconds} reps"
        }
}
