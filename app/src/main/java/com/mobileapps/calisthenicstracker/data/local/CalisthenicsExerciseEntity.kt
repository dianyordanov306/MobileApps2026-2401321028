package com.mobileapps.calisthenicstracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mobileapps.calisthenicstracker.data.model.ExerciseCategory
import com.mobileapps.calisthenicstracker.data.model.WorkoutProgress

@Entity(tableName = "calisthenics_exercises")
data class CalisthenicsExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: ExerciseCategory,
    val targetRepsOrSeconds: Int,
    val isTimed: Boolean = false,
    val completedSets: Int = 0,
    val skillLevel: Int = 1,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun progressPercent(): Int = WorkoutProgress.exercisePercent(completedSets)
}
