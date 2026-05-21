package com.example.saiyanmodeapp.saiyanmode.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.saiyanmodeapp.saiyanmode.data.SetLog
import com.example.saiyanmodeapp.saiyanmode.data.WorkoutRepository
import com.example.saiyanmodeapp.saiyanmode.navigation.Screen
import kotlin.math.abs

// Per-set log entry
private data class ActiveSetLog(val weight: Float, val reps: Int)

@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(navController: NavController, workoutId: Int) {

    val workouts by WorkoutRepository.workouts.collectAsState()
    val workout  = workouts.firstOrNull { it.id == workoutId }
    val restTime by AppSettings.restTimerSeconds

    if (workout == null || workout.exercises.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Workout not found.", color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { navController.popBackStack() }) { Text("Go Back") }
            }
        }
        return
    }

    val exercises = workout.exercises
    var currentIndex by remember { mutableIntStateOf(0) }
    val exercise = exercises[currentIndex]
    val setsTarget = exercise.sets

    // Per-exercise current set index (0-based, so "Set 1 of 4" = index 0)
    val currentSetPerExercise = remember { mutableStateListOf(*Array(exercises.size) { 0 }) }
    // Per-exercise set logs: list of lists
    val setLogs = remember {
        mutableStateListOf(*Array(exercises.size) { mutableListOf< ActiveSetLog>() })
    }

    // Current weight and reps inputs for this exercise
    var currentWeight by remember(currentIndex) { mutableFloatStateOf(60f) }
    var currentReps   by remember(currentIndex) { mutableIntStateOf(
        exercise.reps.split("-").firstOrNull()?.trim()?.toIntOrNull() ?: 8
    ) }

    var showFinishDialog by remember { mutableStateOf(false) }

    // Horizontal swipe gesture state
    var dragAccumulated by remember { mutableFloatStateOf(0f) }
    val swipeThreshold = 80f

    val currentSet = currentSetPerExercise[currentIndex]   // 0-based
    val logsForExercise = setLogs[currentIndex]

    // ── Finish dialog ──────────────────────────────────────────────────
    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("Finish Workout?") },
            text  = { Text("Great work! This will be saved to your history.") },
            confirmButton = {
                Button(onClick = {
                    val totalSets = setLogs.sumOf { it.size }
                    val estimatedMin = (totalSets * 2).coerceAtLeast(5)

                    // Build a flat list of SetLog entries across all exercises
                    val allLogs = exercises.flatMapIndexed { i, exercise ->
                        setLogs[i].map { log ->
                            SetLog(
                                exerciseName = exercise.name,
                                weight = log.weight,
                                reps = log.reps
                            )
                        }
                    }

                    WorkoutRepository.recordWorkoutComplete(
                        workoutName = workout.name,
                        category = workout.category,
                        durationMinutes = estimatedMin,
                        setLogs = allLogs
                    )
                    navController.navigate(Screen.Progress.route) {
                        popUpTo(Screen.Home.route)
                    }
                }) { Text("Finish") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showFinishDialog = false }) { Text("Continue") }
            }
        )
    }

    // ── Main UI ───────────────────────────────────────────────────────
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(currentIndex) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (abs(dragAccumulated) >= swipeThreshold) {
                            if (dragAccumulated < 0 && currentIndex < exercises.size - 1)
                                currentIndex++
                            else if (dragAccumulated > 0 && currentIndex > 0)
                                currentIndex--
                        }
                        dragAccumulated = 0f
                    }
                ) { _, dragAmount -> dragAccumulated += dragAmount }
            }
    ) {

        // Top bar: exercise name + set indicator + rest timer label
        TopAppBar(
            title = { Text(exercise.name, fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                Text(
                    "Rest: ${restTime}s",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 16.dp)
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        // "Set N of M" header
        Text(
            text = "Set ${(currentSet + 1).coerceAtMost(setsTarget)} of $setsTarget",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        // ── Weight & Reps steppers ─────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Weight stepper
            StepperBox(
                label = "Weight (${AppSettings.unit.value})",
                value = if (AppSettings.unit.value == "lbs")
                            String.format("%.1f", currentWeight * 2.20462f)
                        else
                            currentWeight.toString(),
                onMinus = { if (currentWeight >= 2.5f) currentWeight -= 2.5f },
                onPlus  = { currentWeight += 2.5f },
                modifier = Modifier.weight(1f)
            )
            // Reps stepper
            StepperBox(
                label  = "Reps",
                value  = currentReps.toString(),
                onMinus = { if (currentReps > 1) currentReps-- },
                onPlus  = { currentReps++ },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Complete Set gold button ───────────────────────────────────
        Button(
            onClick = {
                if (currentSet < setsTarget) {
                    setLogs[currentIndex] = (logsForExercise +
                        ActiveSetLog(AppSettings.toKg(currentWeight), currentReps)).toMutableList()
                    currentSetPerExercise[currentIndex] = currentSet + 1
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(52.dp),
            enabled = currentSet < setsTarget,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor   = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(Icons.Default.Check, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(
                if (currentSet >= setsTarget) "All Sets Done ✓" else "✓  Complete Set",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── Previous Sets table ────────────────────────────────────────
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(
                "Previous Sets",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Header row
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Set", Modifier.weight(0.5f), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(AppSettings.unit.value,  Modifier.weight(1f), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Reps",Modifier.weight(1f), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.weight(0.5f))
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

            // Log rows – show all sets targets, filled or empty
            for (s in 1..setsTarget) {
                val log = logsForExercise.getOrNull(s - 1)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("$s", Modifier.weight(0.5f),
                        color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        if (log != null) AppSettings.displayWeight(log.weight) else "–",
                        Modifier.weight(1f),
                        color = if (log != null) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        if (log != null) "${log.reps} reps" else "–",
                        Modifier.weight(1f),
                        color = if (log != null) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    // Tick for completed sets
                    if (log != null) {
                        Icon(Icons.Default.Check, contentDescription = "Done",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .weight(0.5f)
                                .size(16.dp))
                    } else {
                        Spacer(Modifier.weight(0.5f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Exercise navigation hint + finish
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "← Swipe to switch exercises →",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = { showFinishDialog = true }) {
                Text("Finish Workout", color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

// ── Reusable stepper component ─────────────────────────────────────────────
@Composable
private fun StepperBox(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus:  () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text(
                value,
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledIconButton(
                    onClick = onMinus,
                    modifier = Modifier.size(36.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease",
                        tint = MaterialTheme.colorScheme.onSurface)
                }
                FilledIconButton(
                    onClick = onPlus,
                    modifier = Modifier.size(36.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increase",
                        tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}
