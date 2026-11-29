package com.mobileapps.calisthenicstracker.ui.detail

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.mobileapps.calisthenicstracker.R
import com.mobileapps.calisthenicstracker.data.local.CalisthenicsExerciseEntity
import com.mobileapps.calisthenicstracker.data.model.WorkoutProgress
import com.mobileapps.calisthenicstracker.data.repository.ExerciseRepository
import com.mobileapps.calisthenicstracker.databinding.ActivityDetailBinding
import com.mobileapps.calisthenicstracker.ui.common.targetLabel
import com.mobileapps.calisthenicstracker.viewmodel.ExerciseViewModel
import com.mobileapps.calisthenicstracker.viewmodel.ExerciseViewModelFactory
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    private val viewModel: ExerciseViewModel by viewModels {
        ExerciseViewModelFactory(ExerciseRepository.from(applicationContext))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.detail_title)

        val exerciseId = intent.getLongExtra(EXTRA_EXERCISE_ID, NO_ID)
        if (exerciseId == NO_ID) {
            finish()
            return
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.observeExercise(exerciseId).collect { exercise ->
                    if (exercise == null) finish() else bind(exercise)
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun bind(item: CalisthenicsExerciseEntity) {
        binding.tvDetailName.text = item.name
        binding.tvDetailCategory.text = item.category.label
        binding.tvDetailTarget.text = targetLabel(item.targetRepsOrSeconds, item.isTimed)
        binding.tvDetailSets.text =
            getString(R.string.sets_progress, item.completedSets, WorkoutProgress.PLANNED_SETS)
        binding.tvDetailLevel.text = getString(R.string.level_format, item.skillLevel)
        binding.progressDetail.setProgressCompat(item.progressPercent(), false)
        binding.tvDetailNotes.text = item.notes.ifBlank { getString(R.string.no_notes) }

        val formatted = DateFormat
            .getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
            .format(Date(item.updatedAt))
        binding.tvDetailUpdated.text = getString(R.string.last_updated, formatted)
        binding.tvDetailUpdated.isVisible = true
    }

    companion object {
        private const val EXTRA_EXERCISE_ID = "extra_exercise_id"
        private const val NO_ID = -1L

        fun newIntent(context: Context, exerciseId: Long): Intent =
            Intent(context, DetailActivity::class.java).putExtra(EXTRA_EXERCISE_ID, exerciseId)
    }
}
