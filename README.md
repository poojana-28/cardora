# Cultural Flashcards

Native Android application built with **Java** and **XML layouts** (Material 3) using an Android Studio-compatible Gradle project structure.

## Project Configuration
- **App Name:** Cultural Flashcards
- **Package Name:** `com.culturalflashcards.app`
- **Language:** Java (Java 17 compatibility) + XML Views (Material 3)
- **Android Gradle Plugin:** `8.9.1`
- **Gradle Wrapper:** `8.11.1`
- **Compile SDK:** `35` (Android 15)
- **Target SDK:** `35`
- **Min SDK:** `24` (Android 7.0)
- **View Binding:** Enabled
- **Persistence:** SQLite (`DatabaseHelper` + `CulturalRepository`) and `SharedPreferences` (`PreferenceManager`)

## Navigation Architecture
- `MainActivity` hosts a `MaterialToolbar`, `FragmentContainerView`, and `BottomNavigationView`.
- `NavigationManager` manages fragment reuse across five sections:
  - **Home** (`HomeFragment`) — learner summary, streak/mastery stats, quick actions, and deck categories
  - **Flashcards** (`FlashcardsFragment`) — browse, filter by category/saved, tap to reveal, mark mastered, bookmark
  - **Quiz** (`QuizFragment`) — multiple-choice quiz generated from stored flashcards with score tracking
  - **Learn** (`LearnFragment`) — structured cultural lessons linked to flashcard decks
  - **Profile** (`ProfileFragment`) — study stats, pronunciation preference toggle, and progress reset
- `NavigationHost` decouples fragments from `MainActivity` for cross-section navigation.

## Folder Structure
```text
app/src/main/
├── AndroidManifest.xml
├── java/com/culturalflashcards/app/
│   ├── CulturalFlashcardsApp.java
│   ├── activities/
│   │   └── MainActivity.java
│   ├── fragments/
│   │   ├── BaseFragment.java
│   │   ├── HomeFragment.java
│   │   ├── FlashcardsFragment.java
│   │   ├── QuizFragment.java
│   │   ├── LearnFragment.java
│   │   └── ProfileFragment.java
│   ├── adapters/
│   │   ├── CategoryAdapter.java
│   │   ├── FlashcardAdapter.java
│   │   ├── LearnLessonAdapter.java
│   │   └── QuizOptionAdapter.java
│   ├── models/
│   │   ├── CultureCategory.java
│   │   ├── Flashcard.java
│   │   ├── LearnLesson.java
│   │   ├── QuizQuestion.java
│   │   └── UserProgress.java
│   ├── database/
│   │   ├── DatabaseHelper.java
│   │   └── CulturalRepository.java
│   └── utilities/
│       ├── Constants.java
│       ├── NavigationHost.java
│       ├── NavigationManager.java
│       ├── PreferenceManager.java
│       ├── SampleDataProvider.java
│       └── UiUtils.java
└── res/
    ├── drawable/         # Vector nav icons, shapes, launcher vectors
    ├── layout/           # Activity, fragment, and RecyclerView item layouts
    ├── menu/             # Bottom navigation menu
    ├── mipmap-anydpi/    # API 24-25 launcher icon fallbacks
    ├── mipmap-anydpi-v26/# Adaptive launcher icons (API 26+)
    ├── values/           # Light theme, colors, strings, dimens
    ├── values-night/     # Dark theme & night colors
    └── xml/              # Backup & data extraction rules
```

## Build & Test
```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
```
