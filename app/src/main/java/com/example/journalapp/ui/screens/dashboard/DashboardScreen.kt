package com.example.journalapp.ui.screens.dashboard

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.ui.components.*
import com.example.journalapp.ui.theme.*
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onBack: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    CloudBackground {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Analytics", style = MaterialTheme.typography.titleLarge, color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (val state = uiState) {
                    is DashboardUiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = HighlightColor)
                        }
                    }
                    is DashboardUiState.Empty -> {
                        EmptyAnalyticsState()
                    }
                    is DashboardUiState.Success -> {
                        DashboardContent(state)
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyAnalyticsState() {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Rounded.TrendingUp,
            contentDescription = null,
            modifier = Modifier.size(100.dp),
            tint = Color.White.copy(alpha = 0.1f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "Insights Pending",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
        Text(
            "Record more reflections to see your emotional flow.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = Color.White.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun DashboardContent(state: DashboardUiState.Success) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        AnalyticsSummaryCard(state.entries.size)

        DashboardCard(title = "Mood Progress") {
            MoodLineChart(state.entries)
        }

        DashboardCard(title = "Emotion Balance") {
            MoodPieChart(state.moodDistribution)
        }

        InsightsSection(state.insights)
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun AnalyticsSummaryCard(count: Int) {
    CloudCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = 12.dp
    ) {
        Column {
            Text(
                "Insights Overview",
                style = MaterialTheme.typography.labelLarge,
                color = HighlightColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Analyzing your last $count reflections",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
        }
    }
}

@Composable
fun DashboardCard(title: String, content: @Composable () -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
        )
        CloudCard(
            modifier = Modifier.fillMaxWidth(),
            alpha = 0.4f
        ) {
            Box(modifier = Modifier.padding(8.dp)) {
                content()
            }
        }
    }
}

@Composable
fun InsightsSection(insights: List<String>) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)) {
            Icon(Icons.Rounded.Insights, contentDescription = null, tint = HighlightColor)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Mood Insights",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
        }
        
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            insights.forEach { insight ->
                CloudCard(
                    modifier = Modifier.fillMaxWidth(),
                    alpha = 0.3f,
                    elevation = 2.dp
                ) {
                    Text(
                        text = insight,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun MoodLineChart(entries: List<JournalEntry>) {
    val sortedEntries = entries.sortedBy { it.date }.takeLast(7)
    val textColor = Color.White.toArgb()
    val primaryColor = AccentColor.toArgb()
    
    AndroidView(
        factory = { context ->
            LineChart(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    500
                )
                description.isEnabled = false
                legend.isEnabled = false
                setTouchEnabled(true)
                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    setDrawGridLines(false)
                    this.textColor = textColor
                    valueFormatter = IndexAxisValueFormatter(sortedEntries.map { 
                        SimpleDateFormat("MM/dd", Locale.getDefault()).format(Date(it.date))
                    })
                }
                axisLeft.apply {
                    this.textColor = textColor
                    axisMinimum = 0f
                    axisMaximum = 10f
                    setDrawGridLines(true)
                    gridColor = 0x20FFFFFF
                }
                axisRight.isEnabled = false
                extraBottomOffset = 10f
            }
        },
        update = { chart ->
            val entriesData = sortedEntries.mapIndexed { index, entry ->
                Entry(index.toFloat(), entry.moodIntensity.toFloat())
            }
            val dataSet = LineDataSet(entriesData, "Mood").apply {
                color = primaryColor
                setCircleColor(primaryColor)
                lineWidth = 3f
                circleRadius = 5f
                setDrawCircleHole(true)
                circleHoleColor = BackgroundDark.toArgb()
                valueTextColor = textColor
                mode = LineDataSet.Mode.CUBIC_BEZIER
                setDrawFilled(true)
                fillColor = primaryColor
                fillAlpha = 60
            }
            chart.data = LineData(dataSet)
            chart.animateX(1200)
        },
        modifier = Modifier.fillMaxWidth().height(220.dp)
    )
}

@Composable
fun MoodPieChart(distribution: Map<String, Float>) {
    val textColor = Color.White.toArgb()
    val colors = listOf(
        HighlightColor.toArgb(),
        AccentColor.toArgb(),
        MoodAnxious.toArgb(),
        MoodSad.toArgb()
    )

    AndroidView(
        factory = { context ->
            PieChart(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    500
                )
                description.isEnabled = false
                legend.apply {
                    this.textColor = textColor
                    verticalAlignment = com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM
                    horizontalAlignment = com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.CENTER
                }
                setHoleColor(0x00000000)
                setTransparentCircleAlpha(0)
                setDrawEntryLabels(false)
            }
        },
        update = { chart ->
            val entries = distribution.map { (mood, percentage) ->
                PieEntry(percentage, mood)
            }
            val dataSet = PieDataSet(entries, "").apply {
                this.colors = colors
                valueTextColor = Color.White.toArgb()
                valueTextSize = 12f
                sliceSpace = 4f
            }
            chart.data = PieData(dataSet)
            chart.animateY(1200)
        },
        modifier = Modifier.fillMaxWidth().height(220.dp)
    )
}
