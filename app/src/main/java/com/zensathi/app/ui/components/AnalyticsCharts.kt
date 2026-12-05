package com.example.studyzen.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyzen.data.local.entity.MoodEntity
import com.example.studyzen.data.local.entity.StressEntity
import com.example.studyzen.ui.theme.Lavender
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint

/**
 * Mood History Line & Bar Chart.
 */
@Composable
fun MoodTrendChart(
    moodList: List<MoodEntity>,
    modifier: Modifier = Modifier,
    height: Float = 160f
) {
    if (moodList.isEmpty()) {
        ChartEmptyState(message = "No mood records yet. Log your mood to see trends!")
        return
    }

    val displayList = moodList.take(7).reversed()

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Mood History (Last ${displayList.size} Entries)",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        )
        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val barWidth = w / (displayList.size * 2f)

                displayList.forEachIndexed { index, mood ->
                    val x = (index * 2 + 0.5f) * barWidth
                    val barHeight = (mood.rating / 5f) * h * 0.75f
                    val y = h - barHeight

                    val barColor = when (mood.moodType) {
                        "Happy", "Good" -> SecondaryMint
                        "Neutral" -> Lavender
                        else -> PrimaryPurple
                    }

                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                }
            }
        }
    }
}

/**
 * Stress Trend Wave Line Chart matching design reference.
 */
@Composable
fun StressTrendChart(
    stressList: List<StressEntity>,
    modifier: Modifier = Modifier,
    height: Float = 160f
) {
    if (stressList.isEmpty()) {
        ChartEmptyState(message = "No stress assessments yet. Complete a self-reflection to view trends!")
        return
    }

    val displayList = stressList.take(7).reversed()

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Stress Level Trend (% Calm)",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        )
        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val stepX = w / (displayList.size - 1).coerceAtLeast(1)

                val points = displayList.mapIndexed { index, stress ->
                    val x = index * stepX
                    val y = h - (stress.stressPercentage / 100f * h * 0.75f) - (h * 0.1f)
                    Offset(x, y)
                }

                if (points.size >= 2) {
                    val path = Path().apply {
                        moveTo(points[0].x, points[0].y)
                        for (i in 1 until points.size) {
                            val pPrev = points[i - 1]
                            val pCurr = points[i]
                            val controlX1 = pPrev.x + (pCurr.x - pPrev.x) / 2
                            val controlY1 = pPrev.y
                            val controlX2 = pPrev.x + (pCurr.x - pPrev.x) / 2
                            val controlY2 = pCurr.y
                            cubicTo(controlX1, controlY1, controlX2, controlY2, pCurr.x, pCurr.y)
                        }
                    }

                    drawPath(
                        path = path,
                        color = SecondaryMint,
                        style = Stroke(width = 3.dp.toPx())
                    )

                    points.forEach { pt ->
                        drawCircle(color = PrimaryPurple, radius = 5.dp.toPx(), center = pt)
                        drawCircle(color = Color.White, radius = 2.dp.toPx(), center = pt)
                    }
                }
            }
        }
    }
}

/**
 * Energy Levels Bar Chart.
 */
@Composable
fun EnergyLevelsChart(
    moodList: List<MoodEntity>,
    modifier: Modifier = Modifier,
    height: Float = 160f
) {
    if (moodList.isEmpty()) return

    val displayList = moodList.take(7).reversed()

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Energy Levels (1 - 10)",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        )
        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val barWidth = w / (displayList.size * 2f)

                displayList.forEachIndexed { index, mood ->
                    val x = (index * 2 + 0.5f) * barWidth
                    val barHeight = (mood.energyLevel / 10f) * h * 0.75f
                    val y = h - barHeight

                    drawRoundRect(
                        color = PrimaryPurple.copy(alpha = 0.8f),
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
    }
}

@Composable
fun ChartEmptyState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp
            ),
            textAlign = TextAlign.Center
        )
    }
}
