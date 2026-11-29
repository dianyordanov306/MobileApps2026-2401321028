package com.mobileapps.calisthenicstracker.data.model

data class ExercisePreview(
    val name: String,
    val category: ExerciseCategory,
    val targetRepsOrSeconds: Int,
    val isTimed: Boolean,
    val completedSets: Int,
    val skillLevel: Int,
    val notes: String
) {
    companion object {
        val samples: List<ExercisePreview> = listOf(
            ExercisePreview("Push-ups", ExerciseCategory.PUSH, 15, false, 3, 2, "Keep the body in a straight line."),
            ExercisePreview("Pull-ups", ExerciseCategory.PULL, 8, false, 2, 2, "Full range of motion, chin over the bar."),
            ExercisePreview("Dips", ExerciseCategory.PUSH, 10, false, 1, 2, "Lean slightly forward, shoulders down."),
            ExercisePreview("Pistol Squat", ExerciseCategory.LEGS, 5, false, 0, 1, "Use a box or support while learning."),
            ExercisePreview("L-sit", ExerciseCategory.CORE, 20, true, 4, 2, "Push the floor away, legs fully straight."),
            ExercisePreview("Handstand", ExerciseCategory.SKILL, 30, true, 1, 1, "Practice against a wall first.")
        )
    }
}
