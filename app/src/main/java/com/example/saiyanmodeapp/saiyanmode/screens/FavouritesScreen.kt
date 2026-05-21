package com.example.saiyanmodeapp.saiyanmode.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.saiyanmodeapp.saiyanmode.data.WorkoutRepository
import com.example.saiyanmodeapp.saiyanmode.navigation.Screen

@Composable
fun FavouritesScreen(navController: NavController) {

    val workouts by WorkoutRepository.workouts.collectAsState()
    val favourites = workouts.filter { it.isFavourite }

    Scaffold(
        topBar = { SaiyanTopBar("Saved Workouts") },
        bottomBar = { BottomNavBar(navController) }
    ) { padding ->

        if (favourites.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "No saved workouts yet.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Tap the heart icon on any workout to save it here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(favourites, key = { it.id }) { workout ->
                    WorkoutCard(
                        workout = workout,
                        onToggleFavourite = { WorkoutRepository.toggleFavourite(workout.id) },
                        onClick = {
                            navController.navigate(Screen.WorkoutDetails.withId(workout.id))
                        }
                    )
                }
            }
        }
    }
}
