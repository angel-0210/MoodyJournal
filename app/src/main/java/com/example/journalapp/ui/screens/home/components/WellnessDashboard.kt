package com.example.journalapp.ui.screens.home.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.journalapp.ui.components.CloudButton
import com.example.journalapp.ui.components.GlassCard
import com.example.journalapp.ui.theme.WellnessGradient

@Composable
fun WellnessDashboard(
    mood: String,
    stressLevel: Int,
    userName: String,
    onStartBreathing: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        Text(
            text = "Welcome back, $userName",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Your emotional resilience is high today.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(modifier = Modifier.fillMaxWidth()) {
            GlassCard(modifier = Modifier.weight(1f)) {
                Column {
                    Text("Mood", style = MaterialTheme.typography.labelMedium)
                    Text(mood, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            GlassCard(modifier = Modifier.weight(1f)) {
                Column {
                    Text("Stress", style = MaterialTheme.typography.labelMedium)
                    Text("$stressLevel/10", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        CloudButton(
            onClick = onStartBreathing,
            text = "Daily Breathing Exercise",
            modifier = Modifier.fillMaxWidth()
        )
    }
}
