# ZenSathi

**Study Better. Feel Better.**

## Project Introduction

ZenSathi is an AI-powered comprehensive Android application designed to combine student academic success with mental wellness. Recognizing the intense pressures of modern academic life, ZenSathi acts as an intelligent companion, providing personalized learning tools, study planning, faculty mentorship features, and integrated mental health resources like mood tracking and meditation—all seamlessly connected in one application.

## Problem Statement

Students often struggle with managing their time, understanding complex syllabi, and dealing with exam-related stress and anxiety. While there are many productivity apps and mental health apps available separately, there is a lack of unified platforms that address the holistic needs of a student—academic excellence combined with psychological well-being.

## Project Objectives

1. **Holistic Support:** Bridge the gap between academic productivity and mental wellness.
2. **AI-Driven Learning:** Utilize generative AI to simplify complex topics, extract key notes, and generate practice materials (MCQs).
3. **Structured Mentorship:** Connect students with faculty members seamlessly.
4. **Stress Reduction:** Provide immediate, accessible tools for stress management (meditation, Pomodoro, CalmBot).

## Major Features

*   **Student Dashboard:** Centralized hub for students to track progress, access study tools, and monitor wellness.
*   **Faculty Dashboard:** Dedicated interface for faculty to manage mentorship and track student progress.
*   **Admin Dashboard:** Platform administration tools.
*   **Guest Demo Mode:** Quick access without account creation to explore the app's capabilities.
*   **Google Authentication:** Fast and secure login mechanism.
*   **AI Syllabus Tutor:** Intelligent breakdown and explanation of syllabus topics.
*   **AI Notes and MCQ Generator:** Automated generation of study materials from provided text.
*   **Smart Study Planner:** AI-assisted scheduling for optimal study sessions.
*   **Mood Tracker:** Daily logging and monitoring of emotional states.
*   **Meditation and Breathing Exercises:** Guided wellness activities to reduce stress.
*   **Pomodoro Timer:** Built-in focus timer to enhance study productivity.
*   **Study Material Library:** Organized repository of academic resources.
*   **Faculty Mentorship:** Direct channels for academic guidance and doubt resolution.

*(Note: Certain advanced AI features require the user to configure an API key within the app settings for full functionality. Features currently in active development or planned for future releases are marked in the Future Scope section.)*

## Screenshots

*(Placeholder for Application Screenshots)*

*   **Login Screen:** `[Insert Screenshot Here]`
*   **Student Dashboard:** `[Insert Screenshot Here]`
*   **Faculty Dashboard:** `[Insert Screenshot Here]`
*   **Admin Dashboard:** `[Insert Screenshot Here]`
*   **AI Tutor:** `[Insert Screenshot Here]`
*   **Mood Tracker:** `[Insert Screenshot Here]`
*   **Study Planner:** `[Insert Screenshot Here]`

## Technology Stack

*   **Platform:** Android
*   **Language:** Kotlin
*   **UI Framework:** Jetpack Compose (Material 3)
*   **Asynchrony:** Kotlin Coroutines
*   **Dependency Injection:** Manual/ViewModel Factories (or Hilt/Dagger if integrated later)
*   **Image Loading:** Coil
*   **AI Integration:** Google Gemini API Integration

## Architecture

The project strictly follows the **MVVM (Model-View-ViewModel)** architectural pattern. 
*   **View:** Built entirely declaratively with Jetpack Compose.
*   **ViewModel:** Manages UI state and communicates with repositories.
*   **Repository:** Single source of truth for data.

## Database Architecture

*   **Local Database:** Room Database
*   **DataStore:** Used for user session and preference management.
*   **Entities:** `UserEntity`, `StudentProfileEntity`, `FacultyProfileEntity`.

## Installation Instructions

1.  Clone the repository:
    ```bash
    git clone https://github.com/AdarshRajM/ZenSathi.git
    ```
2.  Open the project in **Android Studio**.
3.  Allow Gradle to sync and download all required dependencies.
4.  *(Optional)* Provide your Gemini/OpenAI API Key within the app's settings if you want to test AI features natively.

## How to Run the Project

1.  Ensure you have an Android emulator configured or a physical device connected via USB/Wi-Fi Debugging.
2.  Select the `app` configuration from the run menu.
3.  Click the **Run** button (Shift + F10) to build and launch the application on your device.

## Security and Privacy

*   **No Hardcoded Secrets:** All API keys are intentionally kept out of the source code and must be supplied by the user locally at runtime to prevent accidental exposure on GitHub.
*   `.gitignore` is properly configured to exclude sensitive files like `*.jks`, `*.keystore`, and local environments.
*   Local database passwords (where applicable) are hashed for security.

## Future Scope

*   Integration with Firebase for real-time cloud sync and remote authentication.
*   Enhanced AI context awareness utilizing Retrieval-Augmented Generation (RAG).
*   Peer-to-peer study groups and chat features.
*   Expanded analytics dashboard for deep learning insights.

## Developer Information

*   **Developer:** Adarsh Raj
*   **GitHub:** [AdarshRajM](https://github.com/AdarshRajM)

## License

This project is proprietary and confidential. Unauthorized copying of this file, via any medium, is strictly prohibited. (Or replace with standard open-source license like MIT if intended for public use).