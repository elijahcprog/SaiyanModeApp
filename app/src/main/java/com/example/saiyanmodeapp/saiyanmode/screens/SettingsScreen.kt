package com.example.saiyanmodeapp.saiyanmode.screens

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.saiyanmodeapp.saiyanmode.navigation.Screen
import com.example.saiyanmodeapp.saiyanmode.notifications.NotificationHelper
import androidx.core.content.edit
import androidx.lifecycle.compose.LocalLifecycleOwner

// Shared dark mode state lifted to top level so Theme.kt can read it
object AppSettings {
    var isDarkMode = mutableStateOf(true)
    var unit = mutableStateOf("kg")
    var restTimerSeconds = mutableIntStateOf(60)

    // Always store weight in kg internally, convert for display only
    fun displayWeight(kg: Float): String {
        return if (unit.value == "lbs") {
            val lbs = kg * 2.20462f
            // Round to nearest 0.5 for clean display
            val rounded = (Math.round(lbs * 2) / 2.0f)
            "$rounded lbs"
        } else {
            "$kg kg"
        }
    }

    // Convert user input back to kg for storage
    fun toKg(value: Float): Float {
        return if (unit.value == "lbs") value / 2.20462f else value
    }

}

@Composable
fun SettingsScreen(navController: NavController) {

    val context = LocalContext.current
    val prefs: SharedPreferences =
        context.getSharedPreferences("saiyan_settings", Context.MODE_PRIVATE)

    // ── State ──────────────────────────────────────────────────────────
    var notificationsEnabled by remember {
        mutableStateOf(prefs.getBoolean("notifications_enabled", false))
    }

    // Dark mode – reads/writes the shared state and persists to prefs
    var darkModeEnabled by AppSettings.isDarkMode
    // Sync initial value from prefs on first composition
    // Re-read prefs every time the screen becomes active
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.currentStateFlow.collect { state ->
            if (state == androidx.lifecycle.Lifecycle.State.RESUMED) {
                AppSettings.unit.value = prefs.getString("units", "kg") ?: "kg"
                AppSettings.restTimerSeconds.intValue = prefs.getInt("rest_timer", 60)
                darkModeEnabled = prefs.getBoolean("dark_mode", true)
                val savedNotifications = prefs.getBoolean("notifications_enabled", false)
                // Also check actual system permission in case user revoked it in phone settings
                val actualPermission = NotificationHelper.hasNotificationPermission(context)
                val effectiveState = savedNotifications && actualPermission
                notificationsEnabled = effectiveState
                // If permission was revoked externally, update the pref to match
                if (!actualPermission && savedNotifications) {
                    prefs.edit { putBoolean("notifications_enabled", false) }
                }
                if (effectiveState) {
                    NotificationHelper.scheduleDailyReminder(context, 8, 0)
                }
            }
        }
    }

    // Units picker
    val unitOptions = listOf("kg", "lbs")
    var selectedUnit by AppSettings.unit
    var showUnitDialog by remember { mutableStateOf(false) }

    // Rest timer picker
    val restOptions = listOf(30, 45, 60, 90, 120)
    var selectedRest by AppSettings.restTimerSeconds

    var showRestDialog by remember { mutableStateOf(false) }

    // About dialog
    var showAboutDialog by remember { mutableStateOf(false) }

    // Version dialog
    var showVersionDialog by remember { mutableStateOf(false) }

    // ── Dialogs ────────────────────────────────────────────────────────

    if (showUnitDialog) {
        AlertDialog(
            onDismissRequest = { showUnitDialog = false },
            title = { Text("Units") },
            text = {
                Column {
                    unitOptions.forEach { unit ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedUnit == unit,
                                onClick = {
                                    selectedUnit = unit
                                    prefs.edit { putString("units", unit) }
                                    showUnitDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(unit)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showUnitDialog = false }) { Text("Close") }
            }
        )
    }

    if (showRestDialog) {
        AlertDialog(
            onDismissRequest = { showRestDialog = false },
            title = { Text("Rest Timer") },
            text = {
                Column {
                    restOptions.forEach { seconds ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedRest == seconds,
                                onClick = {
                                    selectedRest = seconds
                                    prefs.edit { putInt("rest_timer", seconds) }
                                    showRestDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("$seconds sec")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRestDialog = false }) { Text("Close") }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About Saiyan Mode") },
            text = {
                Text(
                    "Saiyan Mode is a workout-focused fitness app designed to help you " +
                            "follow structured training routines and stay consistent with your goals.\n\n" +
                            "Browse workouts by category, track your sets and reps, save favourites, " +
                            "create custom routines, and maintain your training streak.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Close") }
            }
        )
    }

    if (showVersionDialog) {
        AlertDialog(
            onDismissRequest = { showVersionDialog = false },
            title = { Text("Version Info") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Version: 1.0.0")
                    Text("Build: 1")
                    Text("Min Android: 7.0 (API 24)")
                    Text("Target Android: API 36")
                    Text("Package: com.example.saiyanmode")
                }
            },
            confirmButton = {
                TextButton(onClick = { showVersionDialog = false }) { Text("Close") }
            }
        )
    }

    // ── UI ─────────────────────────────────────────────────────────────
    Scaffold(
        topBar = { SaiyanTopBar("Settings") },
        bottomBar = { BottomNavBar(navController) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            SectionLabel("Preferences")

            SettingsRowValue(
                icon = Icons.Default.Scale,
                label = "Units",
                value = selectedUnit,
                onClick = { showUnitDialog = true }
            )

            SettingsRowValue(
                icon = Icons.Default.Timer,
                label = "Rest Timer",
                value = "$selectedRest sec",
                onClick = { showRestDialog = true }
            )

            SettingsRowToggle(
                icon = Icons.Default.DarkMode,
                label = "Dark Mode",
                checked = darkModeEnabled,
                onCheckedChange = { enabled ->
                    darkModeEnabled = enabled
                    prefs.edit { putBoolean("dark_mode", enabled) }
                }
            )

            SettingsRowToggle(
                icon = Icons.Default.Notifications,
                label = "Reminders",
                checked = notificationsEnabled,
                onCheckedChange = { enabled ->
                    if (enabled && !NotificationHelper.hasNotificationPermission(context)) {
                        // Save the intended state before navigating so it's correct on return
                        prefs.edit { putBoolean("notifications_enabled", true) }
                        navController.navigate(Screen.Notifications.route)
                    } else {
                        notificationsEnabled = enabled
                        prefs.edit { putBoolean("notifications_enabled", enabled) }
                        if (enabled)
                            NotificationHelper.scheduleDailyReminder(context, 8, 0)
                        else
                            NotificationHelper.cancelDailyReminder(context)
                    }
                }
            )

            Spacer(Modifier.height(8.dp))

            SectionLabel("About")

            SettingsRowNav(
                icon = Icons.Default.Info,
                label = "About Saiyan Mode",
                onClick = { showAboutDialog = true }
            )

            SettingsRowNav(
                icon = Icons.Default.Tag,
                label = "Version 1.0.0",
                onClick = { showVersionDialog = true }
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

// ── Section label ──────────────────────────────────────────────────────────

@Composable
private fun SectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

// ── Row components ─────────────────────────────────────────────────────────

@Composable
private fun SettingsRowValue(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(label, modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurface)
            Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Default.ChevronRight, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun SettingsRowToggle(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(label, modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurface)
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

@Composable
private fun SettingsRowNav(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(label, modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurface)
            Icon(Icons.Default.ChevronRight, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp))
        }
    }
}
