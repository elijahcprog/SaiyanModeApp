package com.example.saiyanmodeapp.saiyanmode.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.saiyanmodeapp.saiyanmode.navigation.Screen
import kotlinx.coroutines.delay

@Composable
fun LoadScreen(navController: NavController) {

    LaunchedEffect(Unit) {
        delay(2200)
        navController.navigate(Screen.Home.route) {
            popUpTo(Screen.Load.route) { inclusive = true }
        }
    }

    // Subtle pulse on the lightning bolt
    val alpha by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.55f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Lightning bolt icon standing in for the logo graphic
            Text(
                text = "⚡",
                fontSize = 96.sp,
                modifier = Modifier.alpha(alpha)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // "SAIYAN" line
            Text(
                text = "SAIYAN",
                fontSize = 52.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 8.sp
            )

            // "MODE" line slightly smaller, same gold
            Text(
                text = "MODE",
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 10.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Unleash your inner warrior.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
