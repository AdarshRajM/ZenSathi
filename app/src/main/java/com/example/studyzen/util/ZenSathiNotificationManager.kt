package com.example.studyzen.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

class ZenSathiNotificationManager(private val context: Context) {

    companion object {
        const val CHANNEL_DAILY_REMINDERS = "channel_daily_reminders"
        const val CHANNEL_EXAM_ALERTS = "channel_exam_alerts"
        const val CHANNEL_STUDY_BREAKS = "channel_study_breaks"
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val dailyChannel = NotificationChannel(
                CHANNEL_DAILY_REMINDERS,
                "Daily Wellness & Mood Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Gentle daily reminders for mood check-ins and sleep routines."
            }

            val examChannel = NotificationChannel(
                CHANNEL_EXAM_ALERTS,
                "Upcoming Exam Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Countdown notifications for scheduled examinations."
            }

            val breakChannel = NotificationChannel(
                CHANNEL_STUDY_BREAKS,
                "Study & Focus Breaks",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Mindful break reminders during long study sessions."
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(dailyChannel)
            notificationManager.createNotificationChannel(examChannel)
            notificationManager.createNotificationChannel(breakChannel)
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    fun sendDailyMoodReminder() {
        if (!hasNotificationPermission()) return

        val builder = NotificationCompat.Builder(context, CHANNEL_DAILY_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Daily Mindful Check-in 🌸")
            .setContentText("How are you feeling today? Take 30 seconds to log your mood and stress.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context).notify(1001, builder.build())
        } catch (_: SecurityException) {}
    }

    @SuppressLint("MissingPermission")
    fun sendExamAlert(subject: String, daysLeft: Int) {
        if (!hasNotificationPermission()) return

        val builder = NotificationCompat.Builder(context, CHANNEL_EXAM_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Upcoming Exam Alert 📚")
            .setContentText("$subject exam is in $daysLeft day${if (daysLeft > 1) "s" else ""}! Stay focused and review key topics.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context).notify(2001, builder.build())
        } catch (_: SecurityException) {}
    }

    @SuppressLint("MissingPermission")
    fun sendStudyBreakReminder() {
        if (!hasNotificationPermission()) return

        val builder = NotificationCompat.Builder(context, CHANNEL_STUDY_BREAKS)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("Mindful Study Break 🫁")
            .setContentText("Great job studying! Take a 5-minute deep breathing break to refresh your mind.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context).notify(3001, builder.build())
        } catch (_: SecurityException) {}
    }
}
