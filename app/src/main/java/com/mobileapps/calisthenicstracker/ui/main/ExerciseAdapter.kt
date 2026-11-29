package com.mobileapps.calisthenicstracker.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mobileapps.calisthenicstracker.R
import com.mobileapps.calisthenicstracker.data.model.ExercisePreview
import com.mobileapps.calisthenicstracker.data.model.WorkoutProgress
import com.mobileapps.calisthenicstracker.databinding.ItemExerciseBinding
import com.mobileapps.calisthenicstracker.ui.common.targetLabel

class ExerciseAdapter(
    private val onItemClick: (ExercisePreview) -> Unit
) : ListAdapter<ExercisePreview, ExerciseAdapter.ExerciseViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
        val binding = ItemExerciseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ExerciseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ExerciseViewHolder(
        private val binding: ItemExerciseBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ExercisePreview) {
            val context = binding.root.context
            binding.tvName.text = item.name
            binding.tvCategory.text = item.category.label
            binding.tvTarget.text = context.targetLabel(item.targetRepsOrSeconds, item.isTimed)
            binding.tvSets.text = context.getString(
                R.string.sets_progress, item.completedSets, WorkoutProgress.PLANNED_SETS
            )
            binding.tvLevel.text = context.getString(R.string.level_format, item.skillLevel)
            binding.progressExercise.setProgressCompat(
                WorkoutProgress.exercisePercent(item.completedSets), false
            )
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<ExercisePreview>() {
        override fun areItemsTheSame(oldItem: ExercisePreview, newItem: ExercisePreview) =
            oldItem.name == newItem.name

        override fun areContentsTheSame(oldItem: ExercisePreview, newItem: ExercisePreview) =
            oldItem == newItem
    }
}
