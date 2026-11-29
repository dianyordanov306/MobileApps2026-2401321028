package com.mobileapps.calisthenicstracker.ui.main

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.mobileapps.calisthenicstracker.R
import com.mobileapps.calisthenicstracker.data.model.ExerciseCategory
import com.mobileapps.calisthenicstracker.data.repository.ExerciseRepository
import com.mobileapps.calisthenicstracker.databinding.ActivityMainBinding
import com.mobileapps.calisthenicstracker.share.ShareHelper
import com.mobileapps.calisthenicstracker.share.WorkoutReportFormatter
import com.mobileapps.calisthenicstracker.ui.common.ExerciseFormDialog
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

    private val chipToCategory: Map<Int, ExerciseCategory?> = mapOf(
        R.id.chipAll to null,
        R.id.chipPush to ExerciseCategory.PUSH,
        R.id.chipPull to ExerciseCategory.PULL,
        R.id.chipLegs to ExerciseCategory.LEGS,
        R.id.chipCore to ExerciseCategory.CORE,
        R.id.chipSkill to ExerciseCategory.SKILL
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        binding.recyclerExercises.layoutManager = LinearLayoutManager(this)
        binding.recyclerExercises.adapter = adapter

        val fabMargin = (16 * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.fabAdd) { view, insets ->
            val bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom
            (view.layoutParams as ViewGroup.MarginLayoutParams).bottomMargin = fabMargin + bottom
            view.requestLayout()
            insets
        }

        binding.fabAdd.setOnClickListener {
            ExerciseFormDialog.show(this, null) { input -> viewModel.addExercise(input) }
        }

        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val chipId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            viewModel.setCategoryFilter(chipToCategory[chipId])
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { render(it) }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean =
        when (item.itemId) {
            R.id.action_share_progress -> {
                shareDailyProgress()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }

    private fun shareDailyProgress() {
        val exercises = viewModel.uiState.value.allExercises
        if (exercises.isEmpty()) {
            Toast.makeText(this, R.string.share_nothing, Toast.LENGTH_SHORT).show()
            return
        }
        ShareHelper.share(
            context = this,
            subject = getString(R.string.share_subject_daily),
            text = WorkoutReportFormatter.formatDaily(exercises, ShareHelper.todayLabel()),
            chooserTitle = getString(R.string.share_chooser_title)
        )
    }

    private fun render(state: ExerciseListState) {
        val visibleExercises = state.exercises
        adapter.submitList(visibleExercises)
        binding.tvEmpty.isVisible = !state.isLoading && visibleExercises.isEmpty()
        binding.tvOverall.text = getString(R.string.overall_progress, state.overallProgressPercent)
        binding.progressOverall.setProgressCompat(state.overallProgressPercent, true)

        val chipId = chipToCategory.entries.first { it.value == state.selectedCategory }.key
        if (binding.chipGroup.checkedChipId != chipId) {
            binding.chipGroup.check(chipId)
        }
    }
}
