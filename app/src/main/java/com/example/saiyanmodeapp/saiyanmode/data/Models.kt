package com.example.saiyanmodeapp.saiyanmode.data

/**
 * Represents a single exercise within a workout.
 */
data class Exercise(
    val id: Int,
    val name: String,
    val sets: Int,
    val reps: String,       // e.g. "8-10" or "12-15"
    val restSeconds: Int,
    val description: String,
    val youtubeQuery: String // search query to open in YouTube
)

/**
 * A named workout plan belonging to a category.
 */
data class Workout(
    val id: Int,
    val name: String,
    val category: String,
    val muscleGroups: String,
    val exercises: List<Exercise>,
    val isFavourite: Boolean = false,
    val isCustom: Boolean = false
)

/**
 * A completed workout entry stored in history.
 */
data class SetLog(
    val exerciseName: String,
    val weight: Float,
    val reps: Int
)

data class WorkoutRecord(
    val id: Long = System.currentTimeMillis(),
    val workoutName: String,
    val category: String,
    val durationMinutes: Int,
    val completedAt: Long = System.currentTimeMillis(),
    val setLogs: List<SetLog> = emptyList()
)


