package com.mobileapps.calisthenicstracker.ui.common

import android.content.Context
import android.content.DialogInterface
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mobileapps.calisthenicstracker.R
import com.mobileapps.calisthenicstracker.data.local.CalisthenicsExerciseEntity
import com.mobileapps.calisthenicstracker.data.model.ExerciseCategory
import com.mobileapps.calisthenicstracker.data.model.ExerciseError
import com.mobileapps.calisthenicstracker.data.model.ExerciseInput
import com.mobileapps.calisthenicstracker.data.model.ExerciseValidator
import com.mobileapps.calisthenicstracker.data.model.WorkoutProgress
import com.mobileapps.calisthenicstracker.databinding.DialogExerciseFormBinding

object ExerciseFormDialog {

    /**
     * Показва диалог за добавяне (initial == null) или редакция на упражнение.
     * [onSubmit] връща грешките от валидацията; диалогът се затваря само при празен резултат.
     */
    fun show(
        context: Context,
        initial: CalisthenicsExerciseEntity?,
        onSubmit: (ExerciseInput) -> Set<ExerciseError>
    ) {
        val binding = DialogExerciseFormBinding.inflate(LayoutInflater.from(context))
        val categories = ExerciseCategory.entries

        binding.actCategory.setAdapter(
            ArrayAdapter(context, android.R.layout.simple_list_item_1, categories.map { it.label })
        )

        if (initial != null) {
            binding.etName.setText(initial.name)
            binding.actCategory.setText(initial.category.label, false)
            binding.etTarget.setText(initial.targetRepsOrSeconds.toString())
            binding.switchTimed.isChecked = initial.isTimed
            binding.etSets.setText(initial.completedSets.toString())
            binding.etLevel.setText(initial.skillLevel.toString())
            binding.etNotes.setText(initial.notes)
        } else {
            binding.actCategory.setText(categories.first().label, false)
            binding.etSets.setText("0")
            binding.etLevel.setText("1")
        }

        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle(if (initial == null) R.string.add_exercise else R.string.edit_exercise)
            .setView(binding.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.save, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val errors = onSubmit(readInput(binding, categories))
                showErrors(context, binding, errors)
                if (errors.isEmpty()) dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun readInput(
        binding: DialogExerciseFormBinding,
        categories: List<ExerciseCategory>
    ): ExerciseInput {
        val categoryLabel = binding.actCategory.text?.toString().orEmpty()
        return ExerciseInput(
            name = binding.etName.text?.toString().orEmpty(),
            category = categories.firstOrNull { it.label == categoryLabel } ?: categories.first(),
            targetRepsOrSeconds = parseInt(binding.etTarget.text?.toString(), default = 0),
            isTimed = binding.switchTimed.isChecked,
            completedSets = parseInt(binding.etSets.text?.toString(), default = 0),
            skillLevel = parseInt(binding.etLevel.text?.toString(), default = 1),
            notes = binding.etNotes.text?.toString().orEmpty()
        )
    }

    private fun parseInt(text: String?, default: Int): Int {
        val trimmed = text?.trim().orEmpty()
        return if (trimmed.isEmpty()) default else trimmed.toIntOrNull() ?: -1
    }

    private fun showErrors(
        context: Context,
        binding: DialogExerciseFormBinding,
        errors: Set<ExerciseError>
    ) {
        binding.tilName.error = when {
            ExerciseError.NAME_EMPTY in errors -> context.getString(R.string.error_name_empty)
            ExerciseError.NAME_TOO_LONG in errors ->
                context.getString(R.string.error_name_long, ExerciseValidator.MAX_NAME_LENGTH)
            else -> null
        }
        binding.tilTarget.error =
            if (ExerciseError.TARGET_INVALID in errors) context.getString(R.string.error_target) else null
        binding.tilSets.error =
            if (ExerciseError.SETS_INVALID in errors) {
                context.getString(R.string.error_sets, WorkoutProgress.PLANNED_SETS)
            } else null
        binding.tilLevel.error =
            if (ExerciseError.LEVEL_INVALID in errors) context.getString(R.string.error_level) else null
    }
}
