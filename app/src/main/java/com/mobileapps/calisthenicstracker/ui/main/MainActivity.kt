package com.mobileapps.calisthenicstracker.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.mobileapps.calisthenicstracker.R
import com.mobileapps.calisthenicstracker.data.model.ExercisePreview
import com.mobileapps.calisthenicstracker.data.model.WorkoutProgress
import com.mobileapps.calisthenicstracker.databinding.ActivityMainBinding
import com.mobileapps.calisthenicstracker.ui.detail.DetailActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        val adapter = ExerciseAdapter { item ->
            val index = ExercisePreview.samples.indexOf(item)
            startActivity(DetailActivity.newIntent(this, index))
        }
        binding.recyclerExercises.layoutManager = LinearLayoutManager(this)
        binding.recyclerExercises.adapter = adapter
        adapter.submitList(ExercisePreview.samples)

        val overall = WorkoutProgress.overallPercent(ExercisePreview.samples.map { it.completedSets })
        binding.tvOverall.text = getString(R.string.overall_progress, overall)
        binding.progressOverall.setProgressCompat(overall, false)
    }
}
