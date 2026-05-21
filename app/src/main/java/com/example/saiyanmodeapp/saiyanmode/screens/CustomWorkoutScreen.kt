package com.example.saiyanmodeapp.saiyanmode.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.MenuAnchorType
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.saiyanmodeapp.saiyanmode.data.Exercise
import com.example.saiyanmodeapp.saiyanmode.data.WorkoutRepository
import com.example.saiyanmodeapp.saiyanmode.navigation.Screen

private data class ExerciseEntry(
    val name: String = "",
    val sets: String = "3",
    val reps: String = "10",
    val restSeconds: String = "60"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomWorkoutScreen(navController: NavController) {

    var workoutName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(WorkoutRepository.categories.first()) }
    var exercises by remember { mutableStateOf(listOf(ExerciseEntry())) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSaved by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }

    if (showSaved) {
        AlertDialog(
            onDismissRequest = { navController.popBackStack() },
            title = { Text("Workout Saved!") },
            text = { Text("\"$workoutName\" has been added to the $selectedCategory category.") },
            confirmButton = {
                Button(onClick = { navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Home.route) { inclusive = true }
                }}) { Text("Go Home") }
            },
            dismissButton = {
                OutlinedButton(onClick = { navController.popBackStack() }) { Text("Back") }
            }
        )
    }

    Scaffold(
        topBar = {
            SaiyanTopBar(
                title = "Create Workout",
                showBack = true,
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Workout name field
            OutlinedTextField(
                value = workoutName,
                onValueChange = { if (it.length <= 60) workoutName = it },
                label = { Text("Workout Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                supportingText = { Text("${workoutName.length}/60") }
            )

            // Category picker
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedCategory,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    WorkoutRepository.categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = { selectedCategory = cat; categoryExpanded = false }
                        )
                    }
                }
            }

            // Exercises section
            Text("Exercises", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

            exercises.forEachIndexed { index, entry ->
                ExerciseEntryCard(
                    entry = entry,
                    index = index,
                    onUpdate = { updated ->
                        exercises = exercises.toMutableList().also { it[index] = updated }
                    },
                    onDelete = if (exercises.size > 1) {
                        { exercises = exercises.toMutableList().also { it.removeAt(index) } }
                    } else null
                )
            }

            OutlinedButton(
                onClick = { exercises = exercises + ExerciseEntry() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Exercise")
            }

            // Error
            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            // Save
            Button(
                onClick = {
                    val mapped = exercises.mapIndexed { i, e ->
                        Exercise(
                            id = i,
                            name = e.name.trim(),
                            sets = e.sets.toIntOrNull() ?: 0,
                            reps = e.reps.trim().ifBlank { "10" },
                            restSeconds = e.restSeconds.toIntOrNull() ?: 60,
                            description = "",
                            youtubeQuery = e.name.trim()
                        )
                    }
                    val error = WorkoutRepository.addCustomWorkout(
                        name = workoutName,
                        category = selectedCategory,
                        exercises = mapped
                    )
                    if (error != null) {
                        errorMessage = error
                    } else {
                        errorMessage = null
                        showSaved = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Save Workout")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ExerciseEntryCard(
    entry: ExerciseEntry,
    index: Int,
    onUpdate: (ExerciseEntry) -> Unit,
    onDelete: (() -> Unit)?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Exercise ${index + 1}", fontWeight = FontWeight.SemiBold)
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove exercise",
                            tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            OutlinedTextField(
                value = entry.name,
                onValueChange = { if (it.length <= 80) onUpdate(entry.copy(name = it)) },
                label = { Text("Exercise Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = entry.sets,
                    onValueChange = { v ->
                        if (v.all { it.isDigit() } && v.length <= 2) onUpdate(entry.copy(sets = v))
                    },
                    label = { Text("Sets") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = entry.reps,
                    onValueChange = { if (it.length <= 10) onUpdate(entry.copy(reps = it)) },
                    label = { Text("Reps") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = entry.restSeconds,
                    onValueChange = { v ->
                        if (v.all { it.isDigit() } && v.length <= 3) onUpdate(entry.copy(restSeconds = v))
                    },
                    label = { Text("Rest (s)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
