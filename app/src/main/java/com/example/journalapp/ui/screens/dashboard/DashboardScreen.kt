package com.example.journalapp.ui.screens.dashboard

import android.graphics.drawable.GradientDrawable
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.ui.components.CloudBackground
import com.example.journalapp.ui.components.CloudCard
import com.example.journalapp.ui.theme.GlassBorder
import com.example.journalapp.ui.theme.MoodHappy
import com.example.journalapp.ui.theme.MoodSad
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
                    title = { 
                        Text(
                            "Insights", 
                            style = MaterialTheme.typography.titleLarge, 
                            color = MaterialTheme.colorScheme.onBackground, 
                            fontWeight = FontWeight.Light,
                            letterSpacing = 1.5.sp
                        ) 
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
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
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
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
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.TrendingUp,
                contentDescription = null,
                modifier = Modifier.size(60.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "Insights Pending",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            "Share more reflections to unlock your emotional patterns.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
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

        DashboardCard(title = "Emotional Flow") {
            MoodLineChart(state.entries)
        }

        DashboardCard(title = "Mood Distribution") {
            MoodPieChart(state.moodDistribution)
        }

        InsightsSection(state.insights)
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun AnalyticsSummaryCard(count: Int) {
    CloudCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Text(
                "Personal Analysis",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Based on your last $count reflections",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Light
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
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
        )
        CloudCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.padding(4.dp)) {
                content()
            }
        }
    }
}

@Composable
fun InsightsSection(insights: List<String>) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)) {
            Icon(Icons.Rounded.Insights, contentDescription = null, tint = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Deep Insights",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold
            )
        }
        
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            insights.forEach { insight ->
                CloudCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                            modifier = Modifier.size(18.dp).offset(y = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = insight,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MoodLineChart(entries: List<JournalEntry>) {
    val sortedEntries = entries.sortedBy { it.date }.takeLast(7)
    val textColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f).toArgb()
    val primaryColor = MaterialTheme.colorScheme.primary.toArgb()
    val backgroundColor = MaterialTheme.colorScheme.onBackground.toArgb()
    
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
                    axisLineColor = GlassBorder.toArgb()
                }
                axisLeft.apply {
                    this.textColor = textColor
                    axisMinimum = 0f
                    axisMaximum = 10f
                    setDrawGridLines(true)
                    gridColor = GlassBorder.toArgb()
                    axisLineColor = GlassBorder.toArgb()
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
                circleRadius = 4f
                setDrawCircleHole(true)
                circleHoleColor = backgroundColor
                valueTextColor = textColor
                mode = LineDataSet.Mode.CUBIC_BEZIER
                setDrawFilled(true)
                fillDrawable = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(primaryColor, 0x00000000)
                )
                fillAlpha = 50
            }
            chart.data = LineData(dataSet)
            chart.animateX(1000)
        },
        modifier = Modifier.fillMaxWidth().height(220.dp)
    )
}

@Composable
fun MoodPieChart(distribution: Map<String, Float>) {
    val textColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f).toArgb()
    val colors = listOf(
        MaterialTheme.colorScheme.primary.toArgb(),
        MaterialTheme.colorScheme.primaryContainer.toArgb(),
        MoodHappy.toArgb(),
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
                    form = com.github.mikephil.charting.components.Legend.LegendForm.CIRCLE
                }
                setHoleColor(0x00000000)
                setTransparentCircleAlpha(0)
                setDrawEntryLabels(false)
                holeRadius = 60f
            }
        },
        update = { chart ->
            val entries = distribution.map { (mood, percentage) ->
                PieEntry(percentage, mood)
            }
            val dataSet = PieDataSet(entries, "").apply {
                this.colors = colors
                valueTextColor = Color.White.toArgb()
                valueTextSize = 10f
                sliceSpace = 3f
            }
            chart.data = PieData(dataSet)
            chart.animateY(1000)
        },
        modifier = Modifier.fillMaxWidth().height(220.dp)
    )
}
