package com.example.studyzen.data.model

data class WellnessResource(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val readTimeMinutes: Int,
    val icon: String,
    val fullContent: String,
    val externalUrl: String? = null,
    val isBookmarked: Boolean = false,
    val progressPercentage: Int = 0
)

val defaultResourceCategories = listOf(
    "All",
    "Exam Stress Management",
    "Sleep Hygiene",
    "Mindfulness",
    "Meditation",
    "Yoga",
    "Healthy Eating",
    "Concentration",
    "Time Management",
    "Emotional Wellbeing"
)

val defaultWellnessResources = listOf(
    WellnessResource(
        id = "res_1",
        title = "Introduction to Meditation",
        category = "Meditation",
        description = "Learn the basics of mindfulness meditation and its profound mental clarity benefits.",
        readTimeMinutes = 3,
        icon = "🧘‍♂️",
        fullContent = """
            Mindfulness meditation is a mental training practice that teaches you to slow down racing thoughts, let go of negativity, and calm both your mind and body.
            
            Key Steps:
            1. Sit comfortably in a quiet space with upright posture.
            2. Close your eyes or soften your gaze.
            3. Focus your attention gentle on your breath entering and leaving your nostrils.
            4. When your mind wanders, gently bring it back without judgment.
            
            Benefits for Students:
            - Reduces exam anxiety by 35%
            - Sharpens memory and working capacity
            - Improves sleep quality
        """.trimIndent(),
        externalUrl = "https://www.mayoclinic.org/tests-procedures/meditation/in-depth/meditation/art-20045858",
        progressPercentage = 50
    ),
    WellnessResource(
        id = "res_2",
        title = "Conquering Pre-Exam Anxiety",
        category = "Exam Stress Management",
        description = "Practical grounding techniques to handle panic and stay composed during exams.",
        readTimeMinutes = 4,
        icon = "🎓",
        fullContent = """
            Pre-exam jitters are completely natural. What matters is how you channel that physiological energy into focused performance.
            
            The 5-4-3-2-1 Grounding Technique:
            - 5 things you can see around you
            - 4 things you can physically feel
            - 3 things you can hear
            - 2 things you can smell
            - 1 deep conscious breath
            
            Study Tip: Break revision into 25-minute Pomodoro chunks to prevent overwhelming mental fatigue.
        """.trimIndent(),
        externalUrl = "https://www.health.harvard.edu/mind-and-mood/test-anxiety-causes-and-remedies",
        progressPercentage = 25
    ),
    WellnessResource(
        id = "res_3",
        title = "Optimal Sleep Hygiene for Students",
        category = "Sleep Hygiene",
        description = "How deep REM sleep consolidates memory and restores cognitive energy.",
        readTimeMinutes = 5,
        icon = "🌙",
        fullContent = """
            Pulling all-nighters actually decreases exam performance by reducing memory recall by up to 40%.
            
            Sleep Rules for Peak Performance:
            - Keep a consistent bedtime and wake-up time.
            - Avoid blue screen light 45 minutes before sleep.
            - Keep your study bedroom cool and dim.
            - Limit afternoon caffeine intake.
        """.trimIndent(),
        externalUrl = "https://www.cdc.gov/sleep/about_sleep/sleep_hygiene.html",
        progressPercentage = 0
    ),
    WellnessResource(
        id = "res_4",
        title = "Brain Food & Healthy Nutrition",
        category = "Healthy Eating",
        description = "Nutrients and hydration strategies to fuel concentration and sustained stamina.",
        readTimeMinutes = 3,
        icon = "🍎",
        fullContent = """
            Your brain consumes 20% of your daily caloric energy. What you eat directly impacts your focus and mood.
            
            Top Brain Foods:
            - Dark leafy greens & blueberries (Antioxidants)
            - Walnuts & Flaxseeds (Omega-3 fatty acids)
            - Green tea (L-theanine for calm alertness)
            - Adequate water intake (Dehydration causes 15% drop in focus)
        """.trimIndent(),
        externalUrl = "https://www.who.int/news-room/fact-sheets/detail/healthy-diet",
        progressPercentage = 0
    ),
    WellnessResource(
        id = "res_5",
        title = "Deep Focus & Time Blocking",
        category = "Time Management",
        description = "Master time blocking and eliminate digital distractions for deep study work.",
        readTimeMinutes = 4,
        icon = "⏱️",
        fullContent = """
            Time blocking is a time management method where you divide your day into distinct blocks of time for specific tasks.
            
            How to Time Block:
            - Group similar subjects together.
            - Assign explicit start and end times.
            - Protect deep focus blocks from phone notifications.
            - Include built-in 10-minute relaxation buffer periods.
        """.trimIndent(),
        externalUrl = "https://www.mayoclinic.org/healthy-lifestyle/stress-management/in-depth/time-management/art-20044456",
        progressPercentage = 10
    ),
    WellnessResource(
        id = "res_6",
        title = "Gentle Desk Yoga for Posture",
        category = "Yoga",
        description = "Simple stretches to relieve neck, shoulder, and back tension after long study sessions.",
        readTimeMinutes = 4,
        icon = "🧘‍♀️",
        fullContent = """
            Sitting for extended study hours compresses the spine and reduces oxygen circulation.
            
            Quick Desk Stretches:
            1. Seated Cat-Cow: Inhale arching back, exhale rounding spine.
            2. Shoulder Rolls: Roll shoulders backward 10 times slowly.
            3. Neck Releases: Gently tilt ear to shoulder holding for 15 seconds.
        """.trimIndent(),
        externalUrl = "https://www.ncbi.nlm.nih.gov/pmc/articles/PMC3193654/",
        progressPercentage = 0
    )
)
