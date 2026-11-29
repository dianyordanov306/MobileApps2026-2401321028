package com.mobileapps.calisthenicstracker.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [CalisthenicsExerciseEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun exerciseDao(): ExerciseDao

    companion object {
        private const val DATABASE_NAME = "calisthenics_tracker.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addCallback(SeedCallback)
                    .build()
                    .also { INSTANCE = it }
            }
    }

    /** Извиква се само при първо създаване на базата, затова seed данните се вмъкват веднъж. */
    private object SeedCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            SeedData.exercises().forEach { exercise ->
                val values = ContentValues().apply {
                    put("name", exercise.name)
                    put("category", exercise.category.name)
                    put("targetRepsOrSeconds", exercise.targetRepsOrSeconds)
                    put("isTimed", if (exercise.isTimed) 1 else 0)
                    put("completedSets", exercise.completedSets)
                    put("skillLevel", exercise.skillLevel)
                    put("notes", exercise.notes)
                    put("updatedAt", exercise.updatedAt)
                }
                db.insert("calisthenics_exercises", SQLiteDatabase.CONFLICT_NONE, values)
            }
        }
    }
}
