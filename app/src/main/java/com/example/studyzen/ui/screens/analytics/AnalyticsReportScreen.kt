package com.example.studyzen.ui.screens.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyzen.data.local.database.ZenSathiDatabase
import com.example.studyzen.data.repository.ZenSathiRepositoryImpl
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import com.example.studyzen.ui.components.ZenSathiGradientCard
import com.example.studyzen.ui.components.ZenSathiOutlinedButton
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.theme.HighlightYellow
import com.example.studyzen.ui.theme.Lavender
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.ZenSathiTheme
import com.example.studyzen.ui.theme.TextDark
import com.example.studyzen.ui.viewmodels.AnalyticsTimeframe
import com.example.studyzen.ui.viewmodels.AnalyticsViewModel

/**
 * Phase 10 Analytics & Wellness Reports Screen matching design reference.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsReportScreen(
    modifier: Modifier = Modifier,
    viewModel: AnalyticsViewModel? = null,
    onNavigateHome: () -> Unit = {}
) {
    val context = LocalContext.current
    val effectiveViewModel = remember {
        viewModel ?: run {
            val db = ZenSathiDatabase.getInstance(context)
            val repo = ZenSathiRepositoryImpl(db)
            AnalyticsViewModel(repo)
        }
    }

    val uiState by effectiveViewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Weekly & Wellness Reports",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Timeframe Filter Chips ("This Week", "This Month", "Last 30 Days")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnalyticsTimeframe.entries.forEach { timeframe ->
                    val isSelected = uiState.selectedTimeframe == timeframe
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) PrimaryPurple else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { effectiveViewModel.selectTimeframe(timeframe) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = timeframe.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }

            // Summary Grid Cards (Matching Left Phone Screen in Reference Image)
            Text(
                text = "${uiState.selectedTimeframe.label}'s Summary",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryMetricCard(
                    icon = "📅",
                    label = "Days Active",
                    value = uiState.daysActiveStr,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricCard(
                    icon = "✓",
                    label = "Tasks Completed",
                    value = uiState.tasksCompletedStr,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryMetricCard(
                    icon = "🎯",
                    label = "Focus Consistency",
                    value = "${uiState.focusConsistencyPercentage}%",
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricCard(
                    icon = "😊",
                    label = "Mood Trend",
                    value = uiState.overallMoodTrend,
                    modifier = Modifier.weight(1f)
                )
            }

            // Daily Task Completion Bar Chart (Matching Left Screen)
            ZenSathiCard {
                Text(
                    text = "Daily Task & Study Completion",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))

                DailyCompletionBarChart(bars = uiState.dailyTaskBars)
            }

            // Overall Wellness Score Badge (Matching Right Phone Screen)
            ZenSathiGradientCard(
                gradient = Brush.verticalGradient(
                    colors = listOf(PrimaryPurple, Lavender)
                )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = Color.White,
                                radius = size.width * 0.44f,
                                style = Stroke(width = 6.dp.toPx())
                            )
                        }
                        Text(
                            text = "${uiState.overallWellnessScore}/5",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 28.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Your Overall Wellness Score",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "You're doing well across most wellness areas with balanced study habits and regular mindfulness check-ins.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.9f)
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Focus Area Recommendations Card (Matching Right Screen)
            ZenSathiElevatedCard {
                Text(
                    text = "Focus Area for You to Work On:",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🤝", fontSize = 26.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = uiState.focusAreaTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Nurture healthy study-life balance and social connections.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            // Meaningful Written Insights Banner (Matching Bottom Banner in Image)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(HighlightYellow.copy(alpha = 0.4f))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🔥 ", fontSize = 22.sp)
                    Text(
                        text = uiState.writtenInsights,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextDark,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            // Action Buttons (Continue to Home & Save Report)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ZenSathiPrimaryButton(
                    text = "Continue to Home",
                    onClick = onNavigateHome,
                    modifier = Modifier.weight(1f)
                )
                ZenSathiOutlinedButton(
                    text = "📥 Report",
                    onClick = {},
                    modifier = Modifier.width(110.dp)
                )
            }
        }
    }
}

@Composable
private fun SummaryMetricCard(
    icon: String,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    ZenSathiCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(PrimaryPurple.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }
    }
}

@Composable
private fun DailyCompletionBarChart(
    bars: List<Pair<String, Int>>,
    height: Float = 140f
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val barWidth = w / (bars.size * 2f)

            bars.forEachIndexed { index, pair ->
                val count = pair.second
                val x = (index * 2 + 0.5f) * barWidth
                val maxVal = 5f
                val barHeight = (count / maxVal) * h * 0.8f
                val y = h - barHeight - 20.dp.toPx()

                // Background Pillar Bar
                drawRoundRect(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, h - 20.dp.toPx()),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )

                // Active Blue/Purple Filled Bar
                drawRoundRect(
                    color = PrimaryPurple,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
        }

        // X-Axis Day Labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            bars.forEach { (label, _) ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    ),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AnalyticsReportScreenPreview() {
    ZenSathiTheme {
        AnalyticsReportScreen()
    }
}
