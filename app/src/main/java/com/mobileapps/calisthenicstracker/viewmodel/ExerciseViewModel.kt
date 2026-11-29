package com.mobileapps.calisthenicstracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mobileapps.calisthenicstracker.data.local.CalisthenicsExerciseEntity
import com.mobileapps.calisthenicstracker.data.model.WorkoutProgress
import com.mobileapps.calisthenicstracker.data.repository.ExerciseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ExerciseListState(
    val isLoading: Boolean = true,
    val exercises: List<CalisthenicsExerciseEntity> = emptyList()
) {
    val overallProgressPercent: Int
        get() = WorkoutProgress.overallPercent(exercises.map { it.completedSets })
}

class ExerciseViewModel(private val repository: ExerciseRepository) : ViewModel() {

    val uiState: StateFlow<ExerciseListState> = repository.exercises
        .map { ExerciseListState(isLoading = false, exercises = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ExerciseListState()
        )

    fun observeExercise(id: Long): Flow<CalisthenicsExerciseEntity?> =
        repository.observeById(id)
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
