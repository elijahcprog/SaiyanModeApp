package com.example.saiyanmodeapp.saiyanmode.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Single source of truth for workout data.
 *
 * Storage strategy
 * ─────────────────
 * • Predefined workouts are seeded in memory.
 * • Favourites, custom workouts, history and streak are persisted in
 *   SharedPreferences using JSON serialisation.  No raw SQL strings are
 *   built from user input, so there is no injection surface.
 * • Input is validated before persistence.
 *
 * Third-party library references (as required by module specification):
 * androidx.core:core-ktx — used for SharedPreferences.edit { } DSL extension.
 *    License: Apache 2.0. https://developer.android.com/jetpack/androidx/releases/core
 *  androidx.navigation:navigation-compose — Jetpack Navigation Component for Compose.
 *    License: Apache 2.0. https://developer.android.com/jetpack/androidx/releases/navigation
 *  androidx.lifecycle:lifecycle-runtime-compose — LocalLifecycleOwner for Settings screen.
 *    License: Apache 2.0. https://developer.android.com/jetpack/androidx/releases/lifecycle
 */

object WorkoutRepository {

    private const val PREF_NAME      = "saiyan_mode_prefs"
    private const val KEY_FAVOURITES = "favourites"
    private const val KEY_CUSTOM     = "custom_workouts"
    private const val KEY_HISTORY    = "workout_history"
    private const val KEY_STREAK     = "streak_count"
    private const val KEY_LAST_DATE  = "last_workout_date"

    private const val MAX_CUSTOM_NAME_LENGTH = 60
    private const val MAX_EXERCISE_NAME_LENGTH = 80

    // ─────────────── seed data ───────────────

    val categories = listOf("Push", "Pull", "Legs", "Core", "Cardio", "Full Body")

    private val seedWorkouts: List<Workout> = listOf(
        // ── Push ──
        Workout(
            1, "Push Day A", "Push", "Chest, Shoulders, Triceps", listOf(
                Exercise(
                    1,
                    "Bench Press",
                    4,
                    "8-10",
                    90,
                    "Flat barbell press. Keep scapula retracted.",
                    "bench press form"
                ),
                Exercise(
                    2,
                    "Incline Dumbbell Press",
                    4,
                    "10-12",
                    75,
                    "Incline at 30-45°. Control the descent.",
                    "incline dumbbell press"
                ),
                Exercise(
                    3,
                    "Shoulder Press",
                    3,
                    "8-10",
                    75,
                    "Press overhead. Avoid excessive lumbar arch.",
                    "shoulder press form"
                ),
                Exercise(
                    4,
                    "Lateral Raises",
                    3,
                    "12-15",
                    60,
                    "Lead with elbows. Slight forward lean.",
                    "lateral raises technique"
                ),
                Exercise(
                    5,
                    "Tricep Pushdown",
                    3,
                    "10-12",
                    60,
                    "Keep elbows pinned to sides.",
                    "tricep pushdown"
                )
            )
        ),
        Workout(
            2, "Push Day B", "Push", "Chest, Shoulders, Triceps", listOf(
                Exercise(
                    6,
                    "Dumbbell Flat Press",
                    4,
                    "10-12",
                    75,
                    "Neutral or pronated grip. Full stretch.",
                    "dumbbell flat press"
                ),
                Exercise(
                    7,
                    "Cable Fly",
                    3,
                    "12-15",
                    60,
                    "Slight elbow bend throughout.",
                    "cable chest fly"
                ),
                Exercise(
                    8,
                    "Arnold Press",
                    3,
                    "10-12",
                    75,
                    "Rotate wrists as you press.",
                    "arnold press"
                ),
                Exercise(
                    9,
                    "Overhead Tricep Extension",
                    3,
                    "10-12",
                    60,
                    "Elbows forward. Full extension.",
                    "overhead tricep extension"
                )
            )
        ),
        // ── Pull ──
        Workout(
            3, "Pull Day A", "Pull", "Back, Biceps", listOf(
                Exercise(
                    10,
                    "Deadlift",
                    4,
                    "5",
                    120,
                    "Hinge at hips. Neutral spine throughout.",
                    "deadlift form"
                ),
                Exercise(
                    11,
                    "Pull-Ups",
                    4,
                    "AMRAP",
                    90,
                    "Full hang. Drive elbows down.",
                    "pull up form"
                ),
                Exercise(
                    12,
                    "Barbell Row",
                    4,
                    "8-10",
                    75,
                    "Hinge forward. Row to lower chest.",
                    "barbell row"
                ),
                Exercise(
                    13,
                    "Hammer Curl",
                    3,
                    "10-12",
                    60,
                    "Neutral grip. No swinging.",
                    "hammer curl"
                )
            )
        ),
        Workout(
            4, "Pull Day B", "Pull", "Back, Biceps", listOf(
                Exercise(
                    14,
                    "Lat Pulldown",
                    4,
                    "10-12",
                    75,
                    "Pull bar to upper chest. Lean back slightly.",
                    "lat pulldown"
                ),
                Exercise(
                    15,
                    "Seated Cable Row",
                    4,
                    "10-12",
                    75,
                    "Keep torso upright. Squeeze shoulder blades.",
                    "seated cable row"
                ),
                Exercise(
                    16,
                    "Face Pulls",
                    3,
                    "15-20",
                    60,
                    "Rope to forehead. External rotation cue.",
                    "face pulls"
                ),
                Exercise(
                    17,
                    "Bicep Curl",
                    3,
                    "10-12",
                    60,
                    "Supinate at top. Slow eccentric.",
                    "bicep curl form"
                )
            )
        ),
        // ── Legs ──
        Workout(
            5, "Leg Day A", "Legs", "Quads, Hamstrings, Glutes", listOf(
                Exercise(
                    18,
                    "Squat",
                    5,
                    "5",
                    120,
                    "Hip crease below parallel. Chest up.",
                    "squat form"
                ),
                Exercise(
                    19,
                    "Romanian Deadlift",
                    4,
                    "8-10",
                    90,
                    "Hinge back. Feel the hamstring stretch.",
                    "romanian deadlift"
                ),
                Exercise(
                    20,
                    "Leg Press",
                    4,
                    "10-12",
                    75,
                    "Feet shoulder-width. Full depth.",
                    "leg press"
                ),
                Exercise(
                    21,
                    "Leg Curl",
                    3,
                    "12-15",
                    60,
                    "Curl to 90°. Hold briefly.",
                    "leg curl machine"
                ),
                Exercise(
                    22,
                    "Calf Raise",
                    4,
                    "15-20",
                    45,
                    "Full range of motion. Pause at top.",
                    "calf raise"
                )
            )
        ),
        // ── Core ──
        Workout(
            6, "Core Circuit", "Core", "Abs, Obliques, Lower Back", listOf(
                Exercise(23, "Plank", 3, "60s", 45, "Neutral spine. Brace abs.", "plank form"),
                Exercise(
                    24,
                    "Dead Bug",
                    3,
                    "10/side",
                    45,
                    "Lower back pressed to floor.",
                    "dead bug exercise"
                ),
                Exercise(
                    25,
                    "Hanging Leg Raise",
                    3,
                    "10-12",
                    60,
                    "Control the swing.",
                    "hanging leg raise"
                ),
                Exercise(
                    26,
                    "Russian Twists",
                    3,
                    "20",
                    45,
                    "Rotate from thoracic spine.",
                    "russian twist"
                )
            )
        ),
        // ── Cardio ──
        Workout(
            7, "HIIT Cardio", "Cardio", "Full Body, Cardiovascular", listOf(
                Exercise(
                    27,
                    "Jump Squats",
                    4,
                    "30s",
                    30,
                    "Land softly. Full squat depth.",
                    "jump squat"
                ),
                Exercise(
                    28,
                    "Burpees",
                    4,
                    "30s",
                    30,
                    "Explosive jump. Chest to floor.",
                    "burpee technique"
                ),
                Exercise(
                    29,
                    "Mountain Climbers",
                    4,
                    "30s",
                    30,
                    "Keep hips level. Drive knees.",
                    "mountain climbers"
                ),
                Exercise(
                    30,
                    "High Knees",
                    4,
                    "30s",
                    30,
                    "Drive arms. Stay on balls of feet.",
                    "high knees"
                )
            )
        ),
        // ── Full Body ──
        Workout(
            8, "Full Body A", "Full Body", "All Major Muscle Groups", listOf(
                Exercise(31, "Squat", 3, "8", 90, "Full depth. Chest up.", "squat form"),
                Exercise(
                    32,
                    "Bench Press",
                    3,
                    "8",
                    90,
                    "Full range. Control eccentric.",
                    "bench press form"
                ),
                Exercise(
                    33,
                    "Barbell Row",
                    3,
                    "8",
                    90,
                    "Hinge. Row to lower chest.",
                    "barbell row"
                ),
                Exercise(
                    34,
                    "Overhead Press",
                    3,
                    "8",
                    90,
                    "Press strict. No leg drive.",
                    "overhead press"
                ),
                Exercise(
                    35,
                    "Romanian Deadlift",
                    3,
                    "10",
                    90,
                    "Hip hinge. Feel stretch.",
                    "romanian deadlift"
                )
            )
        )
    )

    // ─────────────── reactive state ───────────────

    private val _workouts = MutableStateFlow<List<Workout>>(emptyList())
    val workouts: StateFlow<List<Workout>> = _workouts.asStateFlow()

    private val _history = MutableStateFlow<List<WorkoutRecord>>(emptyList())
    val history: StateFlow<List<WorkoutRecord>> = _history.asStateFlow()

    private val _streak = MutableStateFlow(0)
    val streak: StateFlow<Int> = _streak.asStateFlow()

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        loadAll()
    }

    // ─────────────── public API ───────────────

    fun toggleFavourite(workoutId: Int) {
        _workouts.value = _workouts.value.map { w ->
            if (w.id == workoutId) w.copy(isFavourite = !w.isFavourite) else w
        }
        persistFavourites()
    }

    /**
     * Creates and saves a custom workout.
     * Returns an error string if validation fails, null on success.
     */
    fun addCustomWorkout(name: String, category: String, exercises: List<Exercise>): String? {
        val trimmedName = name.trim()
        if (trimmedName.isBlank()) return "Workout name cannot be empty."
        if (trimmedName.length > MAX_CUSTOM_NAME_LENGTH)
            return "Workout name must be $MAX_CUSTOM_NAME_LENGTH characters or fewer."
        if (category !in categories) return "Invalid category."
        if (exercises.isEmpty()) return "Add at least one exercise."
        exercises.forEach { ex ->
            if (ex.name.isBlank()) return "Exercise name cannot be empty."
            if (ex.name.length > MAX_EXERCISE_NAME_LENGTH)
                return "Exercise name must be $MAX_EXERCISE_NAME_LENGTH characters or fewer."
            if (ex.sets < 1 || ex.sets > 20) return "Sets must be between 1 and 20."
        }
        val newId = (_workouts.value.maxOfOrNull { it.id } ?: 1000) + 1
        val workout = Workout(
            newId,
            trimmedName,
            category,
            "Custom",
            exercises,
            isFavourite = true,
            isCustom = true
        )
        _workouts.value = _workouts.value + workout
        persistCustomWorkouts()
        return null
    }

    fun deleteCustomWorkout(workoutId: Int): Boolean {
        val target = _workouts.value.firstOrNull { it.id == workoutId && it.isCustom }
            ?: return false
        _workouts.value = _workouts.value - target
        persistCustomWorkouts()
        return true
    }

    fun recordWorkoutComplete(workoutName: String, category: String, durationMinutes: Int, setLogs: List<SetLog> = emptyList()) {
        val record = WorkoutRecord(
            workoutName = workoutName.take(100),
            category = category,
            durationMinutes = durationMinutes.coerceIn(1, 600),
            setLogs = setLogs
        )
        _history.value = listOf(record) + _history.value
        updateStreak()
        persistHistory()
    }

    // ─────────────── persistence ───────────────

    private fun loadAll() {
        val favouriteIds = loadFavouriteIds()
        val customWorkouts = loadCustomWorkouts()
        val merged = seedWorkouts.map { w ->
            w.copy(isFavourite = w.id in favouriteIds)
        } + customWorkouts
        _workouts.value = merged
        _history.value = loadHistory()
        _streak.value = prefs.getInt(KEY_STREAK, 0)
    }

    private fun loadFavouriteIds(): Set<Int> {
        return try {
            val json = prefs.getString(KEY_FAVOURITES, "[]") ?: "[]"
            val arr = JSONArray(json)
            (0 until arr.length()).map { arr.getInt(it) }.toSet()
        } catch (_: Exception) { emptySet() }
    }

    private fun persistFavourites() {
        val arr = JSONArray()
        _workouts.value.filter { it.isFavourite }.forEach { arr.put(it.id) }
        prefs.edit { putString(KEY_FAVOURITES, arr.toString()) }
    }

    private fun loadCustomWorkouts(): List<Workout> {
        return try {
            val json = prefs.getString(KEY_CUSTOM, "[]") ?: "[]"
            val arr = JSONArray(json)
            (0 until arr.length()).map { workoutFromJson(arr.getJSONObject(it)) }
        } catch (_: Exception) { emptyList() }
    }

    private fun persistCustomWorkouts() {
        val arr = JSONArray()
        _workouts.value.filter { it.isCustom }.forEach { arr.put(workoutToJson(it)) }
        prefs.edit { putString(KEY_CUSTOM, arr.toString()) }
    }

    private fun loadHistory(): List<WorkoutRecord> {
        return try {
            val json = prefs.getString(KEY_HISTORY, "[]") ?: "[]"
            val arr = JSONArray(json)
            (0 until arr.length()).map { recordFromJson(arr.getJSONObject(it)) }
        } catch (_: Exception) { emptyList() }
    }

    private fun persistHistory() {
        val arr = JSONArray()
        // Keep at most 200 records to bound storage
        _history.value.take(200).forEach { arr.put(recordToJson(it)) }
        prefs.edit { putString(KEY_HISTORY, arr.toString()) }
    }

    private fun updateStreak() {
        val today = SimpleDateFormat("yyyyMMdd", Locale.US)
            .format(Date())
        val last = prefs.getString(KEY_LAST_DATE, "")
        val newStreak = when {
            last == today -> _streak.value
            last == previousDay(today) -> _streak.value + 1
            else -> 1
        }
        _streak.value = newStreak
        prefs.edit {
            putInt(KEY_STREAK, newStreak)
            putString(KEY_LAST_DATE, today)
        }
    }

    private fun previousDay(yyyyMMdd: String): String {
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.US)
        val cal = Calendar.getInstance().apply { time = sdf.parse(yyyyMMdd)!! }
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return sdf.format(cal.time)
    }

    // ─────────────── JSON helpers ───────────────

    private fun workoutToJson(w: Workout): JSONObject = JSONObject().apply {
        put("id", w.id); put("name", w.name); put("category", w.category)
        put("muscleGroups", w.muscleGroups); put("isFavourite", w.isFavourite)
        val exArr = JSONArray()
        w.exercises.forEach { exArr.put(exerciseToJson(it)) }
        put("exercises", exArr)
    }

    private fun workoutFromJson(obj: JSONObject): Workout {
        val exArr = obj.getJSONArray("exercises")
        val exercises = (0 until exArr.length()).map { exerciseFromJson(exArr.getJSONObject(it)) }
        return Workout(
            id = obj.getInt("id"),
            name = obj.getString("name"),
            category = obj.getString("category"),
            muscleGroups = obj.optString("muscleGroups", "Custom"),
            exercises = exercises,
            isFavourite = obj.optBoolean("isFavourite", false),
            isCustom = true
        )
    }

    private fun exerciseToJson(e: Exercise): JSONObject = JSONObject().apply {
        put("id", e.id); put("name", e.name); put("sets", e.sets)
        put("reps", e.reps); put("restSeconds", e.restSeconds)
        put("description", e.description); put("youtubeQuery", e.youtubeQuery)
    }

    private fun exerciseFromJson(obj: JSONObject) = Exercise(
        id = obj.getInt("id"), name = obj.getString("name"),
        sets = obj.getInt("sets"), reps = obj.getString("reps"),
        restSeconds = obj.optInt("restSeconds", 60),
        description = obj.optString("description", ""),
        youtubeQuery = obj.optString("youtubeQuery", obj.getString("name"))
    )

    private fun recordToJson(r: WorkoutRecord): JSONObject = JSONObject().apply {
        put("id", r.id)
        put("workoutName", r.workoutName)
        put("category", r.category)
        put("durationMinutes", r.durationMinutes)
        put("completedAt", r.completedAt)
        val logsArr = JSONArray()
        r.setLogs.forEach { log ->
            logsArr.put(JSONObject().apply {
                put("exerciseName", log.exerciseName)
                put("weight", log.weight)
                put("reps", log.reps)
            })
        }
        put("setLogs", logsArr)
    }

    private fun recordFromJson(obj: JSONObject) = WorkoutRecord(
        id = obj.getLong("id"),
        workoutName = obj.getString("workoutName"),
        category = obj.getString("category"),
        durationMinutes = obj.getInt("durationMinutes"),
        completedAt = obj.getLong("completedAt"),
        setLogs = try {
            val arr = obj.getJSONArray("setLogs")
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                SetLog(
                    exerciseName = o.getString("exerciseName"),
                    weight = o.getDouble("weight").toFloat(),
                    reps = o.getInt("reps")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    )
}
