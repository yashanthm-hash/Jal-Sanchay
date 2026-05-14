# Project Plan

RainCollector is an Android app (Target API 36) that helps users track rainwater harvesting. It features a setup screen for roof area/tank capacity, a rainfall logging system (mm), a dashboard with a water tank visual and impact score (household water days), historical reports via Room DB, and a tips section. It uses Material Design 3 and MVVM architecture.

## Project Brief

# RainCollector - Project Brief

## Features

*   **Harvesting Setup**: Users can initialize their profile by inputting roof area and tank capacity, enabling accurate calculation of harvesting potential.
*   **Rainfall Logging**: A simple manual entry system for daily rainfall (mm), which automatically calculates liters saved using a localized runoff coefficient formula.
*   **Visual Dashboard**: A dynamic dashboard featuring a "Water Tank" progress visual that fills in real-time and an "Impact Score" that converts savings into "household water days."
*   **Historical Data & Reports**: Utilizes a local database to store logs, providing users with comprehensive monthly reports on total water saved and sustainability progress.
*   **Harvesting Tips**: A dedicated educational section offering best practices and tips for maximizing rainwater collection efficiency.

## High-Level Technical Stack
*   **Language**: Kotlin
*   **UI Framework**: Jetpack Compose with Material Design 3 (M3)
*   **Navigation**: Jetpack Navigation
*   **Architecture**: MVVM (Model-View-ViewModel)
*   **Persistence**: Room Database
*   **Target Android Version**: API 36 (Android 16 - Preview/Future)

## Implementation Steps

### Task_1_Foundation_Room: Initialize Material 3 theme and set up Room Database with entities for UserProfile and RainLog.
- **Status:** COMPLETED
- **Updates:** Initialized Material 3 theme with energetic colors, enabled edge-to-edge, and set up Room Database with UserProfile and RainLog entities. Implemented RainRepository for data management. Verified build success. Target SDK updated to 37.
- **Acceptance Criteria:**
  - Room Database and Repository are implemented
  - UserProfile and RainLog entities are defined
  - Material 3 color scheme and theme are applied

### Task_2_Navigation_Setup: Implement Jetpack Navigation and the Harvesting Setup screen for users to input roof area and tank capacity.
- **Status:** COMPLETED
- **Updates:** Implemented Jetpack Navigation 3 with Setup and Dashboard routes. Created the Setup screen with input validation and data persistence to Room. Added logic to MainActivity to route users based on profile existence. Verified build success.
- **Acceptance Criteria:**
  - Navigation graph is established
  - Setup screen persists data to Room/DataStore
  - UI matches design in input_images/image_0.jpeg

### Task_3_Dashboard_Logging: Develop the rainfall logging manual entry and the main dashboard with the water tank visual and impact score.
- **Status:** COMPLETED
- **Updates:** Developed the dashboard with a custom animated Water Tank visual and an Impact Score card. Implemented rainfall logging with a manual entry dialog that uses the harvesting formula. Integrated DashboardViewModel with RainRepository for reactive state updates. Verified math logic and build success.
- **Acceptance Criteria:**
  - Rainfall entry calculates liters saved using runoff coefficient
  - Dashboard shows dynamic water tank visual
  - Impact score converts savings to water days
  - UI matches design in input_images/image_0.jpeg

### Task_4_History_Tips: Implement the historical data reports screen and the educational harvesting tips section.
- **Status:** COMPLETED
- **Updates:** Implemented the historical data reports screen with monthly aggregation of water savings. Developed the educational harvesting tips section with Material 3 cards and icons. Updated navigation to include these screens and added entry points from the dashboard. Verified edge-to-edge support and build success.
- **Acceptance Criteria:**
  - Monthly reports display total water saved
  - History logs are retrieved from Room DB
  - Harvesting tips section is functional
  - UI matches design in input_images/image_0.jpeg

### Task_5_Polish_Verify: Create an adaptive app icon, implement full edge-to-edge display, and perform final verification.
- **Status:** COMPLETED
- **Updates:** Completed final polish and verification. Verified Material 3 theme, full edge-to-edge support, and functional core features (Setup, Dashboard, Logging, History, Tips). Verified the presence of an adaptive app icon. Critic agent confirmed stability and requirement alignment with a successful final verdict.
- **Acceptance Criteria:**
  - Adaptive app icon matches app function
  - Full Edge-to-Edge display implemented
  - Build passes and app does not crash
  - App stability and requirement alignment confirmed
- **Duration:** N/A

