package com.example.saiyanmodeapp

import com.example.saiyanmodeapp.saiyanmode.data.Exercise
import org.junit.Assert.*
import org.junit.Test

/**
 * Local unit tests for validation and business logic that do NOT require
 * an Android context.  These run on the JVM and execute fast.
 */
class WorkoutValidationUnitTest {

    // Simulate addCustomWorkout validation inline so tests are context-free
    private fun validateWorkout(
        name: String,
        category: String,
        exercises: List<Exercise>
    ): String? {
        val validCategories = listOf("Push", "Pull", "Legs", "Core", "Cardio", "Full Body")
        val trimmedName = name.trim()
        if (trimmedName.isBlank()) return "Workout name cannot be empty."
        if (trimmedName.length > 60) return "Workout name must be 60 characters or fewer."
        if (category !in validCategories) return "Invalid category."
        if (exercises.isEmpty()) return "Add at least one exercise."
        exercises.forEach { ex ->
            if (ex.name.isBlank()) return "Exercise name cannot be empty."
            if (ex.name.length > 80) return "Exercise name must be 80 characters or fewer."
            if (ex.sets < 1 || ex.sets > 20) return "Sets must be between 1 and 20."
        }
        return null
    }

    private fun makeExercise(name: String = "Squat", sets: Int = 3) =
        Exercise(1, name, sets, "10", 60, "", name)

    // ─── happy path ──────────────────────────────────────────────────────

    @Test
    fun validWorkout_returnsNoError() {
        val error = validateWorkout("My Workout", "Push", listOf(makeExercise()))
        assertNull("Valid workout should produce no error", error)
    }

    @Test
    fun validWorkout_withAllCategories() {
        val categories = listOf("Push", "Pull", "Legs", "Core", "Cardio", "Full Body")
        categories.forEach { cat ->
            val error = validateWorkout("Test", cat, listOf(makeExercise()))
            assertNull("Category $cat should be valid", error)
        }
    }

    // ─── name validation ─────────────────────────────────────────────────

    @Test
    fun blankName_returnsError() {
        val error = validateWorkout("   ", "Push", listOf(makeExercise()))
        assertNotNull(error)
        assertTrue(error!!.contains("empty", ignoreCase = true))
    }

    @Test
    fun emptyName_returnsError() {
        val error = validateWorkout("", "Push", listOf(makeExercise()))
        assertNotNull(error)
    }

    @Test
    fun tooLongName_returnsError() {
        val longName = "A".repeat(61)
        val error = validateWorkout(longName, "Push", listOf(makeExercise()))
        assertNotNull(error)
        assertTrue(error!!.contains("60"))
    }

    @Test
    fun exactlyMaxLengthName_isValid() {
        val maxName = "A".repeat(60)
        val error = validateWorkout(maxName, "Push", listOf(makeExercise()))
        assertNull(error)
    }

    // ─── category validation ─────────────────────────────────────────────

    @Test
    fun invalidCategory_returnsError() {
        val error = validateWorkout("My Workout", "Swimming", listOf(makeExercise()))
        assertNotNull(error)
        assertTrue(error!!.contains("Invalid", ignoreCase = true))
    }

    @Test
    fun sqlInjectionInCategory_returnsError() {
        val error = validateWorkout("Test", "'; DROP TABLE workouts; --", listOf(makeExercise()))
        assertNotNull("SQL injection attempt should fail validation", error)
    }

    // ─── exercise validation ──────────────────────────────────────────────

    @Test
    fun noExercises_returnsError() {
        val error = validateWorkout("My Workout", "Push", emptyList())
        assertNotNull(error)
        assertTrue(error!!.contains("exercise", ignoreCase = true))
    }

    @Test
    fun blankExerciseName_returnsError() {
        val error = validateWorkout("My Workout", "Push", listOf(makeExercise(name = "  ")))
        assertNotNull(error)
    }

    @Test
    fun tooLongExerciseName_returnsError() {
        val error = validateWorkout("My Workout", "Push",
            listOf(makeExercise(name = "X".repeat(81))))
        assertNotNull(error)
        assertTrue(error!!.contains("80"))
    }

    @Test
    fun zeroSets_returnsError() {
        val error = validateWorkout("My Workout", "Push", listOf(makeExercise(sets = 0)))
        assertNotNull(error)
    }

    @Test
    fun tooManySets_returnsError() {
        val error = validateWorkout("My Workout", "Push", listOf(makeExercise(sets = 21)))
        assertNotNull(error)
    }

    @Test
    fun maxValidSets_isAccepted() {
        val error = validateWorkout("My Workout", "Push", listOf(makeExercise(sets = 20)))
        assertNull(error)
    }

    @Test
    fun minValidSets_isAccepted() {
        val error = validateWorkout("My Workout", "Push", listOf(makeExercise(sets = 1)))
        assertNull(error)
    }

    // ─── multiple exercises ───────────────────────────────────────────────

    @Test
    fun multipleValidExercises_accepted() {
        val exercises = listOf(
            makeExercise("Bench Press", 4),
            makeExercise("Overhead Press", 3),
            makeExercise("Tricep Pushdown", 3)
        )
        val error = validateWorkout("Full Push", "Push", exercises)
        assertNull(error)
    }

    @Test
    fun oneInvalidExerciseInList_returnsError() {
        val exercises = listOf(
            makeExercise("Bench Press", 3),
            makeExercise("", 3)             // blank name
        )
        val error = validateWorkout("Push", "Push", exercises)
        assertNotNull(error)
    }

    // ─── arithmetic sanity ───────────────────────────────────────────────

    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }
}
