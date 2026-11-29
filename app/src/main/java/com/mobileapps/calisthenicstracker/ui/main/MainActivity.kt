package com.mobileapps.calisthenicstracker.ui.main

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.mobileapps.calisthenicstracker.R
import com.mobileapps.calisthenicstracker.data.repository.ExerciseRepository
import com.mobileapps.calisthenicstracker.databinding.ActivityMainBinding
import com.mobileapps.calisthenicstracker.ui.detail.DetailActivity
import com.mobileapps.calisthenicstracker.viewmodel.ExerciseListState
import com.mobileapps.calisthenicstracker.viewmodel.ExerciseViewModel
import com.mobileapps.calisthenicstracker.viewmodel.ExerciseViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: ExerciseViewModel by viewModels {
        ExerciseViewModelFactory(ExerciseRepository.from(applicationContext))
    }

    private val adapter = ExerciseAdapter { exercise ->
        startActivity(DetailActivity.newIntent(this, exercise.id))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        binding.recyclerExercises.layoutManager = LinearLayoutManager(this)
        binding.recyclerExercises.adapter = adapter

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { render(it) }
            }
        }
    }

    private fun render(state: ExerciseListState) {
        adapter.submitList(state.exercises)
        binding.tvEmpty.isVisible = !state.isLoading && state.exercises.isEmpty()
        binding.tvOverall.text = getString(R.string.overall_progress, state.overallProgressPercent)
        binding.progressOverall.setProgressCompat(state.overallProgressPercent, true)
    }
}
