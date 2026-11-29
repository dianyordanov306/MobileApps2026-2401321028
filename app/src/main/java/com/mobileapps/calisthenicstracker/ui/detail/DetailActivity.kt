package com.mobileapps.calisthenicstracker.ui.detail

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.mobileapps.calisthenicstracker.R
import com.mobileapps.calisthenicstracker.data.model.ExercisePreview
import com.mobileapps.calisthenicstracker.data.model.WorkoutProgress
import com.mobileapps.calisthenicstracker.databinding.ActivityDetailBinding
import com.mobileapps.calisthenicstracker.ui.common.targetLabel

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.detail_title)

        val item = ExercisePreview.samples.getOrNull(intent.getIntExtra(EXTRA_INDEX, -1))
        if (item == null) {
            finish()
            return
        }
        bind(item)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun bind(item: ExercisePreview) {
        binding.tvDetailName.text = item.name
        binding.tvDetailCategory.text = item.category.label
        binding.tvDetailTarget.text = targetLabel(item.targetRepsOrSeconds, item.isTimed)
        binding.tvDetailSets.text =
            getString(R.string.sets_progress, item.completedSets, WorkoutProgress.PLANNED_SETS)
        binding.tvDetailLevel.text = getString(R.string.level_format, item.skillLevel)
        binding.progressDetail.setProgressCompat(
            WorkoutProgress.exercisePercent(item.completedSets), false
        )
        binding.tvDetailNotes.text = item.notes.ifBlank { getString(R.string.no_notes) }
    }

    companion object {
        private const val EXTRA_INDEX = "extra_index"

        fun newIntent(context: Context, index: Int): Intent =
            Intent(context, DetailActivity::class.java).putExtra(EXTRA_INDEX, index)
    }
}
