package com.example.journalapp.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.journalapp.ui.components.CloudButton
import com.example.journalapp.ui.components.GlassCard
import com.example.journalapp.ui.theme.MoodAngry
import com.example.journalapp.ui.theme.WellnessGradient

@Composable
fun BurnoutAlertCard(onAction: () -> Unit) {
    Surface(
        onClick = onAction,
        color = MoodAngry.copy(alpha = 0.1f),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MoodAngry.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MoodAngry.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Warning, contentDescription = null, tint = MoodAngry, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Burnout Risk Detected",
                    style = MaterialTheme.typography.titleSmall,
                    color = MoodAngry,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "You've shown signs of high stress lately. Take a moment for yourself.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MoodAngry.copy(alpha = 0.8f)
                )
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MoodAngry.copy(alpha = 0.4f))
        }
    }
}

@Composable
fun WellnessDashboard(
    mood: String,
    stressLevel: Int,
    userName: String,
    modifier: Modifier = Modifier,
    burnoutAlert: Boolean = false,
    onStartBreathing: () -> Unit,
    onStartAiCoach: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        if (burnoutAlert) {
            BurnoutAlertCard(onStartAiCoach)
            Spacer(modifier = Modifier.height(24.dp))
        }

        Text(
            text = "Welcome back, $userName",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (burnoutAlert) "Let's focus on recovery today." else "Your emotional resilience is high today.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(modifier = Modifier.fillMaxWidth()) {
            GlassCard(modifier = Modifier.weight(1f)) {
                Column {
                    Text(
                        text = "Mood",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                    Text(mood, color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            GlassCard(modifier = Modifier.weight(1f)) {
                Column {
                    Text(
                        text = "Stress",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                    Text("$stressLevel/10",
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        CloudButton(
            onClick = onStartBreathing,
            text = "Daily Breathing Exercise",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onStartAiCoach,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text("AI Personalized Guidance", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}
