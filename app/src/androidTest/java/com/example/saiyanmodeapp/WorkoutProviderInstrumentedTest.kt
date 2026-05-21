package com.example.saiyanmodeapp

import android.content.ContentResolver
import android.database.Cursor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.saiyanmodeapp.saiyanmode.data.WorkoutRepository
import com.example.saiyanmodeapp.saiyanmode.provider.WorkoutContentProvider
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented tests for [WorkoutContentProvider].
 *
 * These run on the emulator so they can exercise the full
 * provider + ContentResolver stack.
 */
@RunWith(AndroidJUnit4::class)
class WorkoutProviderInstrumentedTest {

    private lateinit var resolver: ContentResolver

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        WorkoutRepository.init(context)   // ensure seed data is loaded
        resolver = context.contentResolver
    }

    // ─── workouts URI ───────────────────────────────────────────────────

    @Test
    fun workoutsUri_returnsNonEmptyCursor() {
        val cursor: Cursor? = resolver.query(
            WorkoutContentProvider.WORKOUTS_URI,
            null, null, null, null
        )
        assertNotNull("Cursor should not be null", cursor)
        cursor!!.use {
            assertTrue("Should have at least one workout", it.count > 0)
        }
    }

    @Test
    fun workoutsUri_hasExpectedColumns() {
        val cursor: Cursor? = resolver.query(
            WorkoutContentProvider.WORKOUTS_URI,
            null, null, null, null
        )
        assertNotNull(cursor)
        cursor!!.use {
            val cols = it.columnNames.toList()
            assertTrue(cols.contains(WorkoutContentProvider.COL_ID))
            assertTrue(cols.contains(WorkoutContentProvider.COL_NAME))
            assertTrue(cols.contains(WorkoutContentProvider.COL_CATEGORY))
            assertTrue(cols.contains(WorkoutContentProvider.COL_IS_FAVOURITE))
            assertTrue(cols.contains(WorkoutContentProvider.COL_IS_CUSTOM))
        }
    }

    @Test
    fun workoutsUri_containsExpectedCategories() {
        val cursor = resolver.query(
            WorkoutContentProvider.WORKOUTS_URI,
            null, null, null, null
        )
        assertNotNull(cursor)
        cursor!!.use {
            val categories = mutableSetOf<String>()
            val catIdx = it.getColumnIndexOrThrow(WorkoutContentProvider.COL_CATEGORY)
            while (it.moveToNext()) {
                categories.add(it.getString(catIdx))
            }
            assertTrue("Should contain Push workouts", categories.contains("Push"))
            assertTrue("Should contain Pull workouts", categories.contains("Pull"))
            assertTrue("Should contain Legs workouts", categories.contains("Legs"))
        }
    }

    // ─── single workout by ID URI ───────────────────────────────────────

    @Test
    fun singleWorkoutUri_returnsCorrectRow() {
        // Get first workout id
        val allCursor = resolver.query(
            WorkoutContentProvider.WORKOUTS_URI,
            arrayOf(WorkoutContentProvider.COL_ID, WorkoutContentProvider.COL_NAME),
            null, null, null
        )
        assertNotNull(allCursor)
        allCursor!!.use {
            assertTrue("Need at least one workout for this test", it.moveToFirst())
            val id = it.getInt(it.getColumnIndexOrThrow(WorkoutContentProvider.COL_ID))
            val expectedName = it.getString(it.getColumnIndexOrThrow(WorkoutContentProvider.COL_NAME))

            val singleUri = WorkoutContentProvider.WORKOUTS_URI.buildUpon().appendPath(id.toString()).build()
            val singleCursor = resolver.query(singleUri, null, null, null, null)
            assertNotNull(singleCursor)
            singleCursor!!.use { sc ->
                assertEquals("Single URI should return exactly 1 row", 1, sc.count)
                sc.moveToFirst()
                val name = sc.getString(sc.getColumnIndexOrThrow(WorkoutContentProvider.COL_NAME))
                assertEquals(expectedName, name)
            }
        }
    }

    @Test
    fun singleWorkoutUri_nonExistentId_returnsEmptyCursor() {
        val uri = WorkoutContentProvider.WORKOUTS_URI.buildUpon().appendPath("999999").build()
        val cursor = resolver.query(uri, null, null, null, null)
        assertNotNull(cursor)
        cursor!!.use {
            assertEquals("Should return 0 rows for unknown id", 0, it.count)
        }
    }

    // ─── categories URI ─────────────────────────────────────────────────

    @Test
    fun categoriesUri_returnsAllSixCategories() {
        val cursor = resolver.query(
            WorkoutContentProvider.CATEGORIES_URI,
            null, null, null, null
        )
        assertNotNull(cursor)
        cursor!!.use {
            assertEquals("Should return exactly 6 categories", 6, it.count)
        }
    }

    @Test
    fun categoriesUri_hasCategory_Cardio() {
        val cursor = resolver.query(
            WorkoutContentProvider.CATEGORIES_URI,
            null, null, null, null
        )
        assertNotNull(cursor)
        cursor!!.use {
            val catIdx = it.getColumnIndexOrThrow(WorkoutContentProvider.COL_CATEGORY)
            val cats = mutableListOf<String>()
            while (it.moveToNext()) cats.add(it.getString(catIdx))
            assertTrue("Cardio should be a category", cats.contains("Cardio"))
        }
    }

    // ─── history URI ─────────────────────────────────────────────────────

    @Test
    fun historyUri_returnsValidCursor() {
        val cursor = resolver.query(
            WorkoutContentProvider.HISTORY_URI,
            null, null, null, null
        )
        assertNotNull("History cursor should not be null", cursor)
        cursor!!.use {
            // History may be empty on a clean install — that's fine
            assertTrue("History count should be >= 0", it.count >= 0)
        }
    }

    @Test
    fun historyUri_hasExpectedColumns() {
        val cursor = resolver.query(
            WorkoutContentProvider.HISTORY_URI,
            null, null, null, null
        )
        assertNotNull(cursor)
        cursor!!.use {
            val cols = it.columnNames.toList()
            assertTrue(cols.contains(WorkoutContentProvider.COL_ID))
            assertTrue(cols.contains(WorkoutContentProvider.COL_NAME))
            assertTrue(cols.contains(WorkoutContentProvider.COL_CATEGORY))
            assertTrue(cols.contains(WorkoutContentProvider.COL_DURATION))
        }
    }

    // ─── unknown URI ────────────────────────────────────────────────────

    @Test
    fun unknownUri_returnsNull() {
        val badUri = WorkoutContentProvider.WORKOUTS_URI.buildUpon().appendPath("badpath/extra").build()
        val cursor = resolver.query(badUri, null, null, null, null)
        // Should either return null or empty — both are acceptable safety behaviours
        cursor?.use { assertEquals(0, it.count) }
        // null is also valid
    }

    // ─── package name sanity ────────────────────────────────────────────

    @Test
    fun packageName_isCorrect() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.saiyanmode", ctx.packageName)
    }
}
