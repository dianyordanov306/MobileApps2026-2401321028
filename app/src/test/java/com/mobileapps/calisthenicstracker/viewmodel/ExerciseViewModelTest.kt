package com.mobileapps.calisthenicstracker.viewmodel

import com.mobileapps.calisthenicstracker.data.local.CalisthenicsExerciseEntity
import com.mobileapps.calisthenicstracker.data.local.ExerciseDao
import com.mobileapps.calisthenicstracker.data.model.ExerciseCategory
import com.mobileapps.calisthenicstracker.data.model.ExerciseError
import com.mobileapps.calisthenicstracker.data.model.WorkoutProgress
import com.mobileapps.calisthenicstracker.data.repository.ExerciseRepository
import com.mobileapps.calisthenicstracker.testExercise
import com.mobileapps.calisthenicstracker.testInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class ExerciseViewModelTest {

    private lateinit var dao: ExerciseDao

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        dao = mock()
        runBlocking { whenever(dao.insert(any())).thenReturn(1L) }
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        initial: List<CalisthenicsExerciseEntity> = emptyList()
    ): ExerciseViewModel {
        whenever(dao.observeAll()).thenReturn(flowOf(initial))
        return ExerciseViewModel(ExerciseRepository(dao))
    }

    @Test
    fun addExercise_withInvalidInput_returnsErrorsAndDoesNotSave() = runTest {
        val viewModel = createViewModel()

        val errors = viewModel.addExercise(testInput(name = "  ", target = 0))

        assertEquals(setOf(ExerciseError.NAME_EMPTY, ExerciseError.TARGET_INVALID), errors)
        verify(dao, never()).insert(any())
    }

    @Test
    fun addExercise_withValidInput_savesTrimmedEntity() = runTest {
        val viewModel = createViewModel()

        val errors = viewModel.addExercise(testInput(name = "  Archer Pull-ups  ", notes = " slow "))

        assertTrue(errors.isEmpty())
        val captor = argumentCaptor<CalisthenicsExerciseEntity>()
        verify(dao).insert(captor.capture())
        assertEquals("Archer Pull-ups", captor.firstValue.name)
        assertEquals("slow", captor.firstValue.notes)
        assertEquals(ExerciseCategory.PULL, captor.firstValue.category)
    }

    @Test
    fun updateExercise_keepsIdOfExistingExercise() = runTest {
        val viewModel = createViewModel()
        val existing = testExercise(id = 9)

        val errors = viewModel.updateExercise(existing, testInput(name = "Ring Dips"))

        assertTrue(errors.isEmpty())
        val captor = argumentCaptor<CalisthenicsExerciseEntity>()
        verify(dao).update(captor.capture())
        assertEquals(9L, captor.firstValue.id)
        assertEquals("Ring Dips", captor.firstValue.name)
    }

    @Test
    fun updateExercise_withInvalidInput_doesNotSave() = runTest {
        val viewModel = createViewModel()

        val errors = viewModel.updateExercise(testExercise(), testInput(level = 99))

        assertEquals(setOf(ExerciseError.LEVEL_INVALID), errors)
        verify(dao, never()).update(any())
    }

    @Test
    fun addSet_incrementsCompletedSets() = runTest {
        val viewModel = createViewModel()

        viewModel.addSet(testExercise(sets = 2))

        val captor = argumentCaptor<CalisthenicsExerciseEntity>()
        verify(dao).update(captor.capture())
        assertEquals(3, captor.firstValue.completedSets)
    }

    @Test
    fun addSet_doesNothingWhenAllSetsAreCompleted() = runTest {
        val viewModel = createViewModel()

        viewModel.addSet(testExercise(sets = WorkoutProgress.PLANNED_SETS))

        verify(dao, never()).update(any())
    }

    @Test
    fun markCompleted_setsAllPlannedSets() = runTest {
        val viewModel = createViewModel()

        viewModel.markCompleted(testExercise(sets = 1))

        val captor = argumentCaptor<CalisthenicsExerciseEntity>()
        verify(dao).update(captor.capture())
        assertEquals(WorkoutProgress.PLANNED_SETS, captor.firstValue.completedSets)
    }

    @Test
    fun deleteExercise_removesItFromDao() = runTest {
        val viewModel = createViewModel()
        val exercise = testExercise(id = 4)

        viewModel.deleteExercise(exercise)

        verify(dao).delete(exercise)
    }

    @Test
    fun uiState_exposesAllExercisesAndOverallProgress() = runTest {
        val viewModel = createViewModel(
            listOf(
                testExercise(id = 1, category = ExerciseCategory.PUSH, sets = 5),
                testExercise(id = 2, category = ExerciseCategory.PULL, sets = 0)
            )
        )

        val state = viewModel.uiState.first { !it.isLoading }

        assertEquals(2, state.exercises.size)
        assertEquals(50, state.overallProgressPercent)
    }

    @Test
    fun categoryFilter_limitsVisibleExercises_butNotOverallProgress() = runTest {
        val viewModel = createViewModel(
            listOf(
                testExercise(id = 1, category = ExerciseCategory.PUSH, sets = 5),
                testExercise(id = 2, category = ExerciseCategory.PULL, sets = 0)
            )
        )
        viewModel.uiState.first { !it.isLoading }

        viewModel.setCategoryFilter(ExerciseCategory.PUSH)
        val filtered = viewModel.uiState.first { it.selectedCategory == ExerciseCategory.PUSH }

        assertEquals(1, filtered.exercises.size)
        assertEquals(ExerciseCategory.PUSH, filtered.exercises.first().category)
        assertEquals(50, filtered.overallProgressPercent)
    }
}
