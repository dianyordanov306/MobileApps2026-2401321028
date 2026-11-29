package com.mobileapps.calisthenicstracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {

    @Query("SELECT * FROM calisthenics_exercises ORDER BY id ASC")
    fun observeAll(): Flow<List<CalisthenicsExerciseEntity>>

    @Query("SELECT * FROM calisthenics_exercises WHERE id = :id")
    fun observeById(id: Long): Flow<CalisthenicsExerciseEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exercise: CalisthenicsExerciseEntity): Long

    @Update
    suspend fun update(exercise: CalisthenicsExerciseEntity)

    @Delete
    suspend fun delete(exercise: CalisthenicsExerciseEntity)
}
