package com.mobileapps.calisthenicstracker.data.model

import com.mobileapps.calisthenicstracker.data.local.CalisthenicsExerciseEntity

data class ExerciseInput(
    val name: String,
    val category: ExerciseCategory,
    val targetRepsOrSeconds: Int,
    val isTimed: Boolean,
    val completedSets: Int,
    val skillLevel: Int,
    val notes: String
) {
    fun toEntity(id: Long = 0): CalisthenicsExerciseEntity = CalisthenicsExerciseEntity(
        id = id,
        name = name.trim(),
        category = category,
        targetRepsOrSeconds = targetRepsOrSeconds,
        isTimed = isTimed,
        completedSets = completedSets,
        skillLevel = skillLevel,
        notes = notes.trim(),
        updatedAt = System.currentTimeMillis()
    )
}
