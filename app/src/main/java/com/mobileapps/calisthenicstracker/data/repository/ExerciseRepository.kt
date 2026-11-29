package com.mobileapps.calisthenicstracker.data.repository

import android.content.Context
import com.mobileapps.calisthenicstracker.data.local.AppDatabase
import com.mobileapps.calisthenicstracker.data.local.CalisthenicsExerciseEntity
import com.mobileapps.calisthenicstracker.data.local.ExerciseDao
import kotlinx.coroutines.flow.Flow

class ExerciseRepository(private val dao: ExerciseDao) {

    val exercises: Flow<List<CalisthenicsExerciseEntity>> = dao.observeAll()

    fun observeById(id: Long): Flow<CalisthenicsExerciseEntity?> = dao.observeById(id)

    suspend fun add(exercise: CalisthenicsExerciseEntity): Long = dao.insert(exercise)

    suspend fun update(exercise: CalisthenicsExerciseEntity) =
        dao.update(exercise.copy(updatedAt = System.currentTimeMillis()))

    suspend fun delete(exercise: CalisthenicsExerciseEntity) = dao.delete(exercise)

    companion object {
        fun from(context: Context): ExerciseRepository =
            ExerciseRepository(AppDatabase.getInstance(context).exerciseDao())
    }
}
