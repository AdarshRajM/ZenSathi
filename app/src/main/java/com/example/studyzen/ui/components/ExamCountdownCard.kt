package com.example.studyzen.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyzen.data.local.entity.ExamEntity

/**
 * Subject Accent Colors matching the design reference image.
 */
fun parseSubjectColor(colorHex: String, subject: String): Color {
    return try {
        when {
            subject.contains("Math", ignoreCase = true) -> Color(0xFFE91E63) // Vibrant Pink/Red
            subject.contains("Geog", ignoreCase = true) -> Color(0xFF00C853) // Green
            subject.contains("Scien", ignoreCase = true) -> Color(0xFF9C27B0) // Purple
            subject.contains("Engli", ignoreCase = true) -> Color(0xFF2979FF) // Blue
            subject.contains("Dram", ignoreCase = true) -> Color(0xFFFF9100) // Orange
            subject.contains("Comp", ignoreCase = true) -> Color(0xFF212121) // Dark
            colorHex.isNotEmpty() && colorHex.startsWith("#") -> Color(android.graphics.Color.parseColor(colorHex))
            else -> Color(0xFF6A5AE0)
        }
    } catch (_: Exception) {
        Color(0xFF6A5AE0)
    }
}

fun getSubjectIcon(subject: String): String {
    return when {
        subject.contains("Math", ignoreCase = true) -> "🧮"
        subject.contains("Geog", ignoreCase = true) -> "🌍"
        subject.contains("Scien", ignoreCase = true) -> "⚛️"
        subject.contains("Engli", ignoreCase = true) -> "📖"
        subject.contains("Dram", ignoreCase = true) -> "🎭"
        subject.contains("Comp", ignoreCase = true) -> "💻"
        else -> "📚"
    }
}

/**
 * Colorful Subject Countdown Card matching design reference image.
 */
@Composable
fun ExamCountdownCard(
    exam: ExamEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardColor = parseSubjectColor(exam.accentColorHex, exam.subject)
    val icon = getSubjectIcon(exam.subject)

    val remainingMs = (exam.examDateTimestamp - System.currentTimeMillis()).coerceAtLeast(0L)
    val totalMins = (remainingMs / (1000 * 60)).toInt()
    val totalHours = totalMins / 60
    val totalDays = totalHours / 24

    val countdownText = when {
        totalDays > 0 -> "$totalDays\nday${if (totalDays > 1) "s" else ""}"
        totalHours > 0 -> "$totalHours\nhours"
        else -> "$totalMins\nminutes"
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardColor)
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = icon, fontSize = 34.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = exam.subject,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 20.sp
                        )
                    )
                    if (exam.topic.isNotEmpty()) {
                        Text(
                            text = exam.topic,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        )
                    }
                }
            }

            // Countdown Badge (Right Side)
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = countdownText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 24.sp,
                        lineHeight = 26.sp
                    ),
                    textAlign = TextAlign.End
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${exam.examDateString} @ ${exam.timeString}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

/**
 * Detailed Exam Inspector Card with Days, Hours, Mins, Secs countdown.
 */
@Composable
fun ExamDetailCard(
    exam: ExamEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardColor = parseSubjectColor(exam.accentColorHex, exam.subject)
    val icon = getSubjectIcon(exam.subject)

    val remainingMs = (exam.examDateTimestamp - System.currentTimeMillis()).coerceAtLeast(0L)
    val secs = (remainingMs / 1000 % 60).toInt()
    val mins = (remainingMs / (1000 * 60) % 60).toInt()
    val hours = (remainingMs / (1000 * 60 * 60) % 24).toInt()
    val days = (remainingMs / (1000 * 60 * 60 * 24)).toInt()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardColor)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Exam Details",
                style = MaterialTheme.typography.labelMedium.copy(color = Color.White.copy(alpha = 0.8f))
            )
            Row {
                Text(
                    text = "Edit",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.clickable(onClick = onEdit).padding(4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(text = icon, fontSize = 42.sp)
        Text(
            text = exam.subject,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )
        Text(
            text = exam.topic,
            style = MaterialTheme.typography.titleMedium.copy(
                color = Color.White.copy(alpha = 0.85f)
            )
        )
        Text(
            text = "${exam.examDateString} - ${exam.timeString}",
            style = MaterialTheme.typography.labelLarge.copy(
                color = Color.White.copy(alpha = 0.75f)
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 4-Part Digital Countdown Counter (Days, Hours, Mins, Secs)
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CountdownUnit(value = String.format("%02d", days), label = "days")
            CountdownUnit(value = String.format("%02d", hours), label = "hours")
            CountdownUnit(value = String.format("%02d", mins), label = "mins")
            CountdownUnit(value = String.format("%02d", secs), label = "secs")
        }

        if (exam.notes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.15f))
                    .padding(12.dp)
            ) {
                Text(
                    text = "Notes: ${exam.notes}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "🗑️ Delete Exam",
            style = MaterialTheme.typography.labelMedium.copy(
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.clickable(onClick = onDelete).padding(6.dp)
        )
    }
}

@Composable
private fun CountdownUnit(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 28.sp
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.White.copy(alpha = 0.8f)
            )
        )
    }
}
