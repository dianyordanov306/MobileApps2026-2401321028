package com.mobileapps.calisthenicstracker.data.model

import com.mobileapps.calisthenicstracker.testInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseValidatorTest {

    @Test
    fun validInput_hasNoErrors() {
        assertTrue(ExerciseValidator.validate(testInput()).isEmpty())
    }

    @Test
    fun blankName_isRejected() {
        assertEquals(
            setOf(ExerciseError.NAME_EMPTY),
            ExerciseValidator.validate(testInput(name = "   "))
        )
    }

    @Test
    fun tooLongName_isRejected() {
        val longName = "a".repeat(ExerciseValidator.MAX_NAME_LENGTH + 1)
        assertEquals(
            setOf(ExerciseError.NAME_TOO_LONG),
            ExerciseValidator.validate(testInput(name = longName))
        )
    }

    @Test
    fun targetBoundaries_areEnforced() {
        assertTrue(ExerciseValidator.validate(testInput(target = 1)).isEmpty())
        assertTrue(ExerciseValidator.validate(testInput(target = ExerciseValidator.MAX_TARGET)).isEmpty())
        assertEquals(
            setOf(ExerciseError.TARGET_INVALID),
            ExerciseValidator.validate(testInput(target = 0))
        )
        assertEquals(
            setOf(ExerciseError.TARGET_INVALID),
            ExerciseValidator.validate(testInput(target = ExerciseValidator.MAX_TARGET + 1))
        )
    }

    @Test
    fun setsBoundaries_areEnforced() {
        assertTrue(ExerciseValidator.validate(testInput(sets = 0)).isEmpty())
        assertTrue(ExerciseValidator.validate(testInput(sets = WorkoutProgress.PLANNED_SETS)).isEmpty())
        assertEquals(
            setOf(ExerciseError.SETS_INVALID),
            ExerciseValidator.validate(testInput(sets = -1))
        )
        assertEquals(
            setOf(ExerciseError.SETS_INVALID),
            ExerciseValidator.validate(testInput(sets = WorkoutProgress.PLANNED_SETS + 1))
        )
    }

    @Test
    fun levelBoundaries_areEnforced() {
        assertEquals(
            setOf(ExerciseError.LEVEL_INVALID),
            ExerciseValidator.validate(testInput(level = 0))
        )
        assertEquals(
            setOf(ExerciseError.LEVEL_INVALID),
            ExerciseValidator.validate(testInput(level = ExerciseValidator.MAX_LEVEL + 1))
        )
    }

    @Test
    fun multipleProblems_areAllReported() {
        val errors = ExerciseValidator.validate(testInput(name = "", target = 0, level = 9))
        assertEquals(
            setOf(ExerciseError.NAME_EMPTY, ExerciseError.TARGET_INVALID, ExerciseError.LEVEL_INVALID),
            errors
        )
    }
}
