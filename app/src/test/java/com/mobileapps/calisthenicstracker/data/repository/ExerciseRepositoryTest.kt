package com.mobileapps.calisthenicstracker.data.repository

import com.mobileapps.calisthenicstracker.data.local.CalisthenicsExerciseEntity
import com.mobileapps.calisthenicstracker.data.local.ExerciseDao
import com.mobileapps.calisthenicstracker.testExercise
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class ExerciseRepositoryTest {

    private lateinit var dao: ExerciseDao
    private lateinit var repository: ExerciseRepository

    @Before
    fun setUp() {
        dao = mock()
        whenever(dao.observeAll()).thenReturn(flowOf(listOf(testExercise())))
        repository = ExerciseRepository(dao)
    }

    @Test
    fun exercises_emitsDataFromDao() = runTest {
        assertEquals(listOf(testExercise()), repository.exercises.first())
    }

    @Test
    fun observeById_delegatesToDao() = runTest {
        val exercise = testExercise(id = 7)
        whenever(dao.observeById(7L)).thenReturn(flowOf(exercise))

        assertEquals(exercise, repository.observeById(7L).first())
    }

    @Test
    fun add_insertsIntoDaoAndReturnsGeneratedId() = runTest {
        val exercise = testExercise(id = 0, name = "Dips")
        whenever(dao.insert(exercise)).thenReturn(42L)

        val id = repository.add(exercise)

        assertEquals(42L, id)
        verify(dao).insert(exercise)
    }

    @Test
    fun update_refreshesUpdatedAtAndKeepsId() = runTest {
        val exercise = testExercise(id = 3)

        repository.update(exercise)

        val captor = argumentCaptor<CalisthenicsExerciseEntity>()
        verify(dao).update(captor.capture())
        assertEquals(3L, captor.firstValue.id)
        assertTrue(captor.firstValue.updatedAt > exercise.updatedAt)
    }

    @Test
    fun delete_removesFromDao() = runTest {
        val exercise = testExercise(id = 5)

        repository.delete(exercise)

        verify(dao).delete(exercise)
    }
}
