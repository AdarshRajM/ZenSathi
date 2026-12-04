package com.example.studyzen.data.model

enum class BreathingPhase(val label: String, val instruction: String) {
    IDLE("Ready", "Tap Start when you are comfortable"),
    INHALE("Breathe In", "Inhale slowly and deeply through your nose..."),
    HOLD_IN("Hold", "Hold gently... relax your shoulders"),
    EXHALE("Breathe Out", "Exhale smoothly through your mouth..."),
    HOLD_OUT("Rest", "Rest and prepare..."),
    COMPLETED("Completed", "Great job! Take a moment to notice how you feel.")
}

data class BreathingExercise(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val inhaleSeconds: Int,
    val holdInSeconds: Int,
    val exhaleSeconds: Int,
    val holdOutSeconds: Int,
    val recommendedFor: String
)

val defaultBreathingExercises = listOf(
    BreathingExercise(
        id = "deep_breathing",
        title = "Deep Breathing",
        description = "Simple rhythmic breathing to lower heart rate and reduce stress.",
        icon = "🫁",
        inhaleSeconds = 4,
        holdInSeconds = 0,
        exhaleSeconds = 4,
        holdOutSeconds = 0,
        recommendedFor = "Daily stress reset & study breaks"
    ),
    BreathingExercise(
        id = "box_breathing",
        title = "Box Breathing",
        description = "Equal 4-part breathing technique used for intense focus and calm.",
        icon = "⏹️",
        inhaleSeconds = 4,
        holdInSeconds = 4,
        exhaleSeconds = 4,
        holdOutSeconds = 4,
        recommendedFor = "Pre-exam focus & nervousness"
    ),
    BreathingExercise(
        id = "mindfulness",
        title = "Mindfulness",
        description = "Soothing balanced breathing for grounding and emotional clarity.",
        icon = "🧘‍♂️",
        inhaleSeconds = 5,
        holdInSeconds = 2,
        exhaleSeconds = 5,
        holdOutSeconds = 0,
        recommendedFor = "Mindful awareness & emotional balance"
    ),
    BreathingExercise(
        id = "guided_relaxation",
        title = "Guided Relaxation",
        description = "Extended exhale breathing to activate the body's parasympathetic relaxation response.",
        icon = "🌸",
        inhaleSeconds = 4,
        holdInSeconds = 2,
        exhaleSeconds = 6,
        holdOutSeconds = 0,
        recommendedFor = "Relieving physical tension & anxiety"
    ),
    BreathingExercise(
        id = "sleep_relaxation",
        title = "4-7-8 Sleep Relaxation",
        description = "Renowned 4-7-8 breathing pattern to calm the nervous system for restful sleep.",
        icon = "🌙",
        inhaleSeconds = 4,
        holdInSeconds = 7,
        exhaleSeconds = 8,
        holdOutSeconds = 0,
        recommendedFor = "Nighttime relaxation & falling asleep"
    ),
    BreathingExercise(
        id = "quick_calm",
        title = "Quick Calm",
        description = "Short 3-second rapid reset to clear study fatigue instantly.",
        icon = "⚡",
        inhaleSeconds = 3,
        holdInSeconds = 0,
        exhaleSeconds = 3,
        holdOutSeconds = 0,
        recommendedFor = "Quick 1-minute study energy reset"
    )
)
