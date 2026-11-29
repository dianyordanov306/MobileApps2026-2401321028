package com.mobileapps.calisthenicstracker.data.model

enum class ExerciseError {
    NAME_EMPTY,
    NAME_TOO_LONG,
    TARGET_INVALID,
    SETS_INVALID,
    LEVEL_INVALID
}

object ExerciseValidator {

    const val MAX_NAME_LENGTH = 40
    const val MAX_TARGET = 999
    const val MIN_LEVEL = 1
    const val MAX_LEVEL = 5

    fun validate(input: ExerciseInput): Set<ExerciseError> {
        val errors = mutableSetOf<ExerciseError>()
        val name = input.name.trim()
        if (name.isEmpty()) {
            errors += ExerciseError.NAME_EMPTY
        } else if (name.length > MAX_NAME_LENGTH) {
            errors += ExerciseError.NAME_TOO_LONG
        }
        if (input.targetRepsOrSeconds !in 1..MAX_TARGET) {
            errors += ExerciseError.TARGET_INVALID
        }
        if (input.completedSets !in 0..WorkoutProgress.PLANNED_SETS) {
            errors += ExerciseError.SETS_INVALID
        }
        if (input.skillLevel !in MIN_LEVEL..MAX_LEVEL) {
            errors += ExerciseError.LEVEL_INVALID
        }
        return errors
    }
}
