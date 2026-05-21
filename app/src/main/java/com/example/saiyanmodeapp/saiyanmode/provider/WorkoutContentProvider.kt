package com.example.saiyanmodeapp.saiyanmode.provider

import android.content.*
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.example.saiyanmodeapp.saiyanmode.data.WorkoutRepository
import androidx.core.net.toUri
import com.example.saiyanmodeapp.saiyanmode.data.Workout

/**
 * Custom ContentProvider exposing workout and history data.
 *
 * Supported URIs
 * ──────────────
 *   content://com.example.saiyanmode.provider/workouts          – all workouts
 *   content://com.example.saiyanmode.provider/workouts/#        – single workout by id
 *   content://com.example.saiyanmode.provider/categories        – distinct categories
 *   content://com.example.saiyanmode.provider/history           – completed workout records
 *
 * Security
 * ────────
 * • Provider is NOT exported (android:exported="false") so only this app
 *   and processes sharing the same UID can access it.
 * • No raw SQL is accepted from callers; all queries are handled by
 *   pattern-matched URI code, eliminating injection risk entirely.
 * • URI matching is strict; unknown paths return null.
 */
class WorkoutContentProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "com.example.saiyanmode.provider"

        val WORKOUTS_URI: Uri = "content://$AUTHORITY/workouts".toUri()
        val CATEGORIES_URI: Uri = "content://$AUTHORITY/categories".toUri()
        val HISTORY_URI: Uri = "content://$AUTHORITY/history".toUri()

        // Column names
        const val COL_ID            = "id"
        const val COL_NAME          = "name"
        const val COL_CATEGORY      = "category"
        const val COL_MUSCLE_GROUPS = "muscle_groups"
        const val COL_IS_FAVOURITE  = "is_favourite"
        const val COL_IS_CUSTOM     = "is_custom"
        const val COL_DURATION      = "duration_minutes"
        const val COL_COMPLETED_AT  = "completed_at"

        private const val CODE_WORKOUTS      = 1
        private const val CODE_WORKOUT_ID    = 2
        private const val CODE_CATEGORIES    = 3
        private const val CODE_HISTORY       = 4

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, "workouts",   CODE_WORKOUTS)
            addURI(AUTHORITY, "workouts/#", CODE_WORKOUT_ID)
            addURI(AUTHORITY, "categories", CODE_CATEGORIES)
            addURI(AUTHORITY, "history",    CODE_HISTORY)
        }
    }

    override fun onCreate(): Boolean {
        // Repository must be initialised via SaiyanApplication before use
        return true
    }

    override fun query(
        uri: Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?
    ): Cursor? {
        return when (uriMatcher.match(uri)) {
            CODE_WORKOUTS -> buildWorkoutCursor(WorkoutRepository.workouts.value)

            CODE_WORKOUT_ID -> {
                val id = uri.lastPathSegment?.toIntOrNull() ?: return null
                val list = WorkoutRepository.workouts.value.filter { it.id == id }
                buildWorkoutCursor(list)
            }

            CODE_CATEGORIES -> {
                val cursor = MatrixCursor(arrayOf(COL_CATEGORY))
                WorkoutRepository.categories.forEach { cursor.addRow(arrayOf(it)) }
                cursor
            }

            CODE_HISTORY -> {
                val cursor = MatrixCursor(arrayOf(
                    COL_ID, COL_NAME, COL_CATEGORY, COL_DURATION, COL_COMPLETED_AT
                ))
                WorkoutRepository.history.value.forEach { r ->
                    cursor.addRow(arrayOf(r.id, r.workoutName, r.category,
                        r.durationMinutes, r.completedAt))
                }
                cursor
            }

            else -> null
        }
    }

    private fun buildWorkoutCursor(
        workouts: List<Workout>
    ): Cursor {
        val cursor = MatrixCursor(arrayOf(
            COL_ID, COL_NAME, COL_CATEGORY, COL_MUSCLE_GROUPS,
            COL_IS_FAVOURITE, COL_IS_CUSTOM
        ))
        workouts.forEach { w ->
            cursor.addRow(arrayOf(
                w.id, w.name, w.category, w.muscleGroups,
                if (w.isFavourite) 1 else 0,
                if (w.isCustom) 1 else 0
            ))
        }
        return cursor
    }

    // This provider is read-only; write operations are handled by the Repository
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun update(uri: Uri, values: ContentValues?, sel: String?, args: Array<out String>?) = 0
    override fun delete(uri: Uri, sel: String?, args: Array<out String>?) = 0

    override fun getType(uri: Uri): String? = when (uriMatcher.match(uri)) {
        CODE_WORKOUTS   -> "vnd.android.cursor.dir/vnd.$AUTHORITY.workouts"
        CODE_WORKOUT_ID -> "vnd.android.cursor.item/vnd.$AUTHORITY.workouts"
        CODE_CATEGORIES -> "vnd.android.cursor.dir/vnd.$AUTHORITY.categories"
        CODE_HISTORY    -> "vnd.android.cursor.dir/vnd.$AUTHORITY.history"
        else -> null
    }
}
