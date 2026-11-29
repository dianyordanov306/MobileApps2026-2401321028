package com.mobileapps.calisthenicstracker.data.local

import androidx.room.TypeConverter
import com.mobileapps.calisthenicstracker.data.model.ExerciseCategory

class Converters {

    @TypeConverter
    fun fromCategory(category: ExerciseCategory): String = category.name

    @TypeConverter
    fun toCategory(value: String): ExerciseCategory =
        runCatching { ExerciseCategory.valueOf(value) }.getOrDefault(ExerciseCategory.SKILL)
}
