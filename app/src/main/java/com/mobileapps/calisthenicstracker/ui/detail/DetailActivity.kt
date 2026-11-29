package com.mobileapps.calisthenicstracker.ui.detail

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mobileapps.calisthenicstracker.R
import com.mobileapps.calisthenicstracker.data.local.CalisthenicsExerciseEntity
import com.mobileapps.calisthenicstracker.data.model.WorkoutProgress
import com.mobileapps.calisthenicstracker.data.repository.ExerciseRepository
import com.mobileapps.calisthenicstracker.databinding.ActivityDetailBinding
import com.mobileapps.calisthenicstracker.share.ShareHelper
import com.mobileapps.calisthenicstracker.share.WorkoutReportFormatter
import com.mobileapps.calisthenicstracker.ui.common.ExerciseFormDialog
import com.mobileapps.calisthenicstracker.ui.common.targetLabel
import com.mobileapps.calisthenicstracker.viewmodel.ExerciseViewModel
import com.mobileapps.calisthenicstracker.viewmodel.ExerciseViewModelFactory
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private var current: CalisthenicsExerciseEntity? = null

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

        binding.btnAddSet.setOnClickListener { current?.let { viewModel.addSet(it) } }
        binding.btnComplete.setOnClickListener { current?.let { viewModel.markCompleted(it) } }
        binding.btnEdit.setOnClickListener { current?.let { showEditDialog(it) } }
        binding.btnDelete.setOnClickListener { current?.let { confirmDelete(it) } }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.observeExercise(exerciseId).collect { exercise ->
                    current = exercise
                    if (exercise == null) finish() else bind(exercise)
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_detail, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean =
        when (item.itemId) {
            R.id.action_share_exercise -> {
                shareCurrentExercise()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun shareCurrentExercise() {
        val exercise = current ?: return
        ShareHelper.share(
            context = this,
            subject = getString(R.string.share_subject_daily),
            text = WorkoutReportFormatter.formatExercise(exercise),
            chooserTitle = getString(R.string.share_chooser_title)
        )
    }

    private fun showEditDialog(exercise: CalisthenicsExerciseEntity) {
        ExerciseFormDialog.show(this, exercise) { input ->
            viewModel.updateExercise(exercise, input)
        }
    }

    private fun confirmDelete(exercise: CalisthenicsExerciseEntity) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, exercise.name))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.deleteExercise(exercise) }
            .show()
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

        val isFinished = item.completedSets >= WorkoutProgress.PLANNED_SETS
        binding.btnAddSet.isEnabled = !isFinished
        binding.btnComplete.isEnabled = !isFinished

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
