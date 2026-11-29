package com.mobileapps.calisthenicstracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mobileapps.calisthenicstracker.data.local.CalisthenicsExerciseEntity
import com.mobileapps.calisthenicstracker.data.model.ExerciseCategory
import com.mobileapps.calisthenicstracker.data.model.ExerciseError
import com.mobileapps.calisthenicstracker.data.model.ExerciseInput
import com.mobileapps.calisthenicstracker.data.model.ExerciseValidator
import com.mobileapps.calisthenicstracker.data.model.WorkoutProgress
import com.mobileapps.calisthenicstracker.data.repository.ExerciseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExerciseListState(
    val isLoading: Boolean = true,
    val allExercises: List<CalisthenicsExerciseEntity> = emptyList(),
    val selectedCategory: ExerciseCategory? = null
) {
    /** Упражнения, филтрирани по избраната категория (null = всички). */
    val exercises: List<CalisthenicsExerciseEntity>
        get() = if (selectedCategory == null) {
            allExercises
        } else {
            allExercises.filter { it.category == selectedCategory }
        }

    /** Общ прогрес върху всички упражнения, независимо от филтъра. */
    val overallProgressPercent: Int
        get() = WorkoutProgress.overallPercent(allExercises.map { it.completedSets })
}

class ExerciseViewModel(private val repository: ExerciseRepository) : ViewModel() {

    private val selectedCategory = MutableStateFlow<ExerciseCategory?>(null)

    val uiState: StateFlow<ExerciseListState> =
        combine(repository.exercises, selectedCategory) { all, category ->
            ExerciseListState(isLoading = false, allExercises = all, selectedCategory = category)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ExerciseListState()
        )

    fun observeExercise(id: Long): Flow<CalisthenicsExerciseEntity?> =
        repository.observeById(id)

    fun setCategoryFilter(category: ExerciseCategory?) {
        selectedCategory.value = category
    }

    /** Create: връща грешките от валидацията; записва само при валиден вход. */
    fun addExercise(input: ExerciseInput): Set<ExerciseError> {
        val errors = ExerciseValidator.validate(input)
        if (errors.isEmpty()) {
            viewModelScope.launch { repository.add(input.toEntity()) }
        }
        return errors
    }

    /** Update: редакция на всички полета. */
    fun updateExercise(existing: CalisthenicsExerciseEntity, input: ExerciseInput): Set<ExerciseError> {
        val errors = ExerciseValidator.validate(input)
        if (errors.isEmpty()) {
            viewModelScope.launch { repository.update(input.toEntity(id = existing.id)) }
        }
        return errors
    }

    /** Update: +1 завършена серия (до PLANNED_SETS). */
    fun addSet(exercise: CalisthenicsExerciseEntity) {
        if (exercise.completedSets >= WorkoutProgress.PLANNED_SETS) return
        viewModelScope.launch {
            repository.update(exercise.copy(completedSets = exercise.completedSets + 1))
        }
    }

    /** Update: маркира упражнението като напълно завършено. */
    fun markCompleted(exercise: CalisthenicsExerciseEntity) {
        viewModelScope.launch {
            repository.update(exercise.copy(completedSets = WorkoutProgress.PLANNED_SETS))
        }
    }

    /** Delete. */
    fun deleteExercise(exercise: CalisthenicsExerciseEntity) {
        viewModelScope.launch { repository.delete(exercise) }
    }
}

class ExerciseViewModelFactory(
    private val repository: ExerciseRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ExerciseViewModel::class.java)) {
            "Unknown ViewModel class: ${modelClass.name}"
        }
        return ExerciseViewModel(repository) as T
    }
}
