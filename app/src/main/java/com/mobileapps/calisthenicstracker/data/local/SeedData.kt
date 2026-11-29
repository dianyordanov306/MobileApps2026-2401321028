package com.mobileapps.calisthenicstracker.data.local

import com.mobileapps.calisthenicstracker.data.model.ExerciseCategory

/** Начални упражнения, които се зареждат при първо създаване на базата. */
object SeedData {

    fun exercises(now: Long = System.currentTimeMillis()): List<CalisthenicsExerciseEntity> = listOf(
        CalisthenicsExerciseEntity(
            name = "Push-ups", category = ExerciseCategory.PUSH, targetRepsOrSeconds = 15,
            isTimed = false, completedSets = 3, skillLevel = 2,
            notes = "Keep the body in a straight line.", updatedAt = now
        ),
        CalisthenicsExerciseEntity(
            name = "Pull-ups", category = ExerciseCategory.PULL, targetRepsOrSeconds = 8,
            isTimed = false, completedSets = 2, skillLevel = 2,
            notes = "Full range of motion, chin over the bar.", updatedAt = now
        ),
        CalisthenicsExerciseEntity(
            name = "Dips", category = ExerciseCategory.PUSH, targetRepsOrSeconds = 10,
            isTimed = false, completedSets = 1, skillLevel = 2,
            notes = "Lean slightly forward, shoulders down.", updatedAt = now
        ),
        CalisthenicsExerciseEntity(
            name = "Pistol Squat", category = ExerciseCategory.LEGS, targetRepsOrSeconds = 5,
            isTimed = false, completedSets = 0, skillLevel = 1,
            notes = "Use a box or support while learning.", updatedAt = now
        ),
        CalisthenicsExerciseEntity(
            name = "L-sit", category = ExerciseCategory.CORE, targetRepsOrSeconds = 20,
            isTimed = true, completedSets = 4, skillLevel = 2,
            notes = "Push the floor away, legs fully straight.", updatedAt = now
        ),
        CalisthenicsExerciseEntity(
            name = "Handstand", category = ExerciseCategory.SKILL, targetRepsOrSeconds = 30,
            isTimed = true, completedSets = 1, skillLevel = 1,
            notes = "Practice against a wall first.", updatedAt = now
        )
    )
}
