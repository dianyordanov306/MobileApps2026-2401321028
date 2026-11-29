package com.mobileapps.calisthenicstracker

import com.mobileapps.calisthenicstracker.data.local.CalisthenicsExerciseEntity
import com.mobileapps.calisthenicstracker.data.model.ExerciseCategory
import com.mobileapps.calisthenicstracker.data.model.ExerciseInput

fun testExercise(
    id: Long = 1L,
    name: String = "Push-ups",
    category: ExerciseCategory = ExerciseCategory.PUSH,
    sets: Int = 0,
    isTimed: Boolean = false,
    notes: String = ""
): CalisthenicsExerciseEntity = CalisthenicsExerciseEntity(
    id = id,
    name = name,
    category = category,
    targetRepsOrSeconds = 10,
    isTimed = isTimed,
    completedSets = sets,
    skillLevel = 1,
    notes = notes,
    updatedAt = 0L
)

fun testInput(
    name: String = "Archer Pull-ups",
    category: ExerciseCategory = ExerciseCategory.PULL,
    target: Int = 6,
    isTimed: Boolean = false,
    sets: Int = 0,
    level: Int = 1,
    notes: String = ""
): ExerciseInput = ExerciseInput(
    name = name,
    category = category,
    targetRepsOrSeconds = target,
    isTimed = isTimed,
    completedSets = sets,
    skillLevel = level,
    notes = notes
)
