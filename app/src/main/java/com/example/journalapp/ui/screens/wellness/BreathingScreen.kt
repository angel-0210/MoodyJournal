package com.example.journalapp.ui.screens.wellness

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.journalapp.ui.components.CloudBackground
import com.example.journalapp.ui.components.CloudButton
import com.example.journalapp.ui.theme.CalmBlue
import com.example.journalapp.ui.theme.SoftLavender
import com.example.journalapp.util.wellness.BreathingPhase
import kotlinx.coroutines.delay

@Composable
fun BreathingScreen(
    onNavigateBack: () -> Unit,
    viewModel: BreathingViewModel = hiltViewModel()
) {
    val currentPhase by viewModel.currentPhase.collectAsState()
    val isExercising by viewModel.isExercising.collectAsState()

    BreathingContent(
        currentPhase = currentPhase,
        isExercising = isExercising,
        onToggleExercise = { viewModel.toggleExercise() },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreathingContent(
    currentPhase: BreathingPhase,
    isExercising: Boolean,
    onToggleExercise: () -> Unit,
    onNavigateBack: () -> Unit
) {
    CloudBackground {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { 
                        Text(
                            "Box Breathing", 
                            style = MaterialTheme.typography.titleLarge, 
                            color = MaterialTheme.colorScheme.onBackground, 
                            fontWeight = FontWeight.Light,
                            letterSpacing = 1.5.sp
                        ) 
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack, 
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                BreathingCircle(phase = currentPhase, isExercising = isExercising)
                
                Spacer(modifier = Modifier.height(64.dp))
                
                Text(
                    text = when (currentPhase) {
                        is BreathingPhase.Inhale -> "Inhale"
                        is BreathingPhase.HoldIn -> "Hold"
                        is BreathingPhase.Exhale -> "Exhale"
                        is BreathingPhase.HoldOut -> "Rest"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.SemiBold
                )
                
                Text(
                    text = "4 Seconds",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(100.dp))

                CloudButton(
                    onClick = onToggleExercise,
                    text = if (isExercising) "Stop" else "Start Exercise",
                    modifier = Modifier.padding(horizontal = 48.dp)
                )
            }
        }
    }
}

@Composable
fun BreathingCircle(phase: BreathingPhase, isExercising: Boolean) {
    val density = LocalDensity.current
    val strokeWidthPx = with(density) { 2.dp.toPx() }

    var timeLeft by remember(phase, isExercising) { mutableIntStateOf(4) }

    LaunchedEffect(phase, isExercising) {
        if (isExercising) {
            timeLeft = 4
            while (timeLeft > 0) {
                delay(1000)
                timeLeft--
            }
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (!isExercising) 1f else when (phase) {
            is BreathingPhase.Inhale -> 1.5f
            is BreathingPhase.HoldIn -> 1.5f
            is BreathingPhase.Exhale -> 1f
            is BreathingPhase.HoldOut -> 1f
        },
        animationSpec = tween(durationMillis = 4000, easing = LinearEasing),
        label = "CircleScale"
    )

    val color by animateColorAsState(
        targetValue = when (phase) {
            is BreathingPhase.Inhale -> CalmBlue
            is BreathingPhase.HoldIn -> SoftLavender
            is BreathingPhase.Exhale -> CalmBlue.copy(alpha = 0.7f)
            is BreathingPhase.HoldOut -> SoftLavender.copy(alpha = 0.7f)
        },
        animationSpec = tween(durationMillis = 4000),
        label = "CircleColor"
    )

    Box(contentAlignment = Alignment.Center) {
        // Outer pulsing ring
        Canvas(modifier = Modifier.size(200.dp).scale(scale)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = 0.3f), Color.Transparent)
                ),
                radius = size.minDimension / 2
            )
            drawCircle(
                color = color,
                radius = size.minDimension / 2,
                style = Stroke(width = strokeWidthPx)
            )
        }

        // Inner solid circle
        Box(
            modifier = Modifier
                .size(120.dp)
                .scale(scale)
                .background(color.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isExercising) {
                Text(
                    text = if (timeLeft > 0) timeLeft.toString() else "1",
                    style = MaterialTheme.typography.displaySmall,
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BreathingExercisePreview(){
    MaterialTheme {
        BreathingContent(
            currentPhase = BreathingPhase.Inhale,
            isExercising = false,
            onToggleExercise = {},
            onNavigateBack = {}
        )
    }
}