package com.example.saiyanmodeapp.saiyanmode.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.saiyanmodeapp.saiyanmode.screens.ActiveWorkoutScreen
import com.example.saiyanmodeapp.saiyanmode.screens.CustomWorkoutScreen
import com.example.saiyanmodeapp.saiyanmode.screens.FavouritesScreen
import com.example.saiyanmodeapp.saiyanmode.screens.HomeScreen
import com.example.saiyanmodeapp.saiyanmode.screens.LoadScreen
import com.example.saiyanmodeapp.saiyanmode.screens.NotificationPermissionScreen
import com.example.saiyanmodeapp.saiyanmode.screens.ProgressScreen
import com.example.saiyanmodeapp.saiyanmode.screens.SettingsScreen
import com.example.saiyanmodeapp.saiyanmode.screens.WorkoutCategoryScreen
import com.example.saiyanmodeapp.saiyanmode.screens.WorkoutDetailsScreen
import com.example.saiyanmodeapp.saiyanmode.screens.WorkoutHistoryScreen
import com.example.saiyanmodeapp.saiyanmode.screens.WorkoutListScreen

sealed class Screen(val route: String) {
    object Load              : Screen("load")
    object Home              : Screen("home")
    object Categories        : Screen("categories")
    object WorkoutList       : Screen("workouts/{category}") {
        fun withCategory(cat: String) = "workouts/$cat"
    }
    object WorkoutDetails    : Screen("details/{workoutId}") {
        fun withId(id: Int) = "details/$id"
    }
    object ActiveWorkout     : Screen("activeWorkout/{workoutId}") {
        fun withId(id: Int) = "activeWorkout/$id"
    }
    object Favourites        : Screen("favourites")
    object CustomWorkout     : Screen("customWorkout")
    object History           : Screen("history")
    object Progress          : Screen("progress")
    object Settings          : Screen("settings")
    object Notifications     : Screen("notifications")
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Load.route
    ) {
        composable(Screen.Load.route) {
            LoadScreen(navController)
        }

        composable(Screen.Home.route) {
            HomeScreen(navController)
        }

        composable(Screen.Categories.route) {
            WorkoutCategoryScreen(navController)
        }

        composable(
            route = Screen.WorkoutList.route,
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStack ->
            val category = backStack.arguments?.getString("category") ?: ""
            WorkoutListScreen(navController, category)
        }

        composable(
            route = Screen.WorkoutDetails.route,
            arguments = listOf(navArgument("workoutId") { type = NavType.IntType })
        ) { backStack ->
            val workoutId = backStack.arguments?.getInt("workoutId") ?: -1
            WorkoutDetailsScreen(navController, workoutId)
        }

        composable(
            route = Screen.ActiveWorkout.route,
            arguments = listOf(navArgument("workoutId") { type = NavType.IntType })
        ) { backStack ->
            val workoutId = backStack.arguments?.getInt("workoutId") ?: -1
            ActiveWorkoutScreen(navController, workoutId)
        }

        composable(Screen.Favourites.route) {
            FavouritesScreen(navController)
        }

        composable(Screen.CustomWorkout.route) {
            CustomWorkoutScreen(navController)
        }

        composable(Screen.History.route) {
            WorkoutHistoryScreen(navController)
        }

        composable(Screen.Progress.route) {
            ProgressScreen(navController)
        }

        composable(Screen.Settings.route) {
            SettingsScreen(navController)
        }

        composable(Screen.Notifications.route) {
            NotificationPermissionScreen(navController)
        }
    }
}
