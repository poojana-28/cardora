# Cardora

## App Name
**Cardora** *(Explore cultures, one card at a time)*

## Description
Cardora is an offline-first native Android educational application for discovering world cultures through interactive 3D flip flashcards, curated cultural guides, randomized quizzes, daily challenges, progress tracking, and achievement badges. Built with a Deep Purple, Indigo, and Soft Lavender Material 3 design system, Cardora persists all user progress, bookmarks, quiz scores, daily challenge points, and unlocked achievements locally in SQLite.

## App ID
- **Application ID:** `com.culturalflashcards.app`
- **Version:** `1.0.0` (`versionCode: 1`)
- **Min SDK:** `24` (Android 7.0)
- **Target / Compile SDK:** `35` (Android 15)

## Tech Stack
- **Language:** Java 17
- **UI & Design:** Android XML Layouts, Material Components 3 (`MaterialCardView`, `BottomNavigationView`, `Chip`, `LinearProgressIndicator`), View Binding, Edge-to-Edge Insets
- **Architecture:** Single-Activity Tab Host (`MainActivity` + `NavigationManager` + `NavigationHost`) with modular `BaseFragment` screens and dedicated detail `AppCompatActivity` flows
- **Local Persistence:** SQLite (`DatabaseHelper` + `CulturalRepository` facade) for categories, flashcards, bookmarks, quiz history, learning progress, completed lessons, daily challenges, and achievements; `SharedPreferences` (`PreferenceManager`) for learner profile & UI preferences
- **Domain Engines:** `FlashcardDeckController`, `QuizEngine`, `QuizQuestionBank` (60+ questions), `DailyChallengeManager`, `AchievementManager`, `SampleDataProvider` (10 cultural categories, 40+ flashcards, 7 learning guides)
- **Build & Testing:** Android Gradle Plugin `8.9.1`, Gradle `8.11.1`, JUnit 4 (`ExampleUnitTest`)

## Tech Flow
```mermaid
flowchart TD
    A["SplashActivity (Cardora Launch)"] --> B["MainActivity + NavigationManager"]

    B --> H["HomeFragment (Dashboard, Daily Fact, Categories)"]
    B --> F["FlashcardsFragment (3D Flip, Search, Filter, Bookmarks)"]
    B --> Q["QuizFragment (Setup, Interactive Quiz, Results & Review)"]
    B --> L["LearnFragment (7 Cultural Topic Categories)"]
    B --> P["ProfileFragment (Stats, Points, Badges, Quiz History, Reset)"]

    H -->|"Tap Category"| CD["CategoryDetailActivity (Deck & Mastery)"]
    H -->|"Daily Challenge"| DC["DailyChallengeActivity (Easy/Medium/Hard + Points)"]
    F -->|"Add Card"| AF["AddFlashcardActivity (Custom Flashcard)"]
    L -->|"Tap Guide"| LD["LearnDetailActivity (Facts, Examples, Related Cards)"]
    LD -->|"Practice Cards"| CD
    P -->|"Saved Cards"| F

    CD --> REPO["CulturalRepository"]
    DC --> REPO
    AF --> REPO
    LD --> REPO
    H --> REPO
    F --> REPO
    Q --> REPO
    L --> REPO
    P --> REPO

    REPO --> DB["SQLite: cultural_flashcards.db (Flashcards, Bookmarks, Progress, Quiz History, Challenges, Achievements, Lessons)"]
    REPO --> PREFS["SharedPreferences (Learner Name, Daily Goal, Display Settings)"]
```

## End Users
- **Students & Lifelong Learners:** Anyone studying world history, geography, anthropology, or global traditions through bite-sized flashcards and quick quizzes.
- **Travelers & Expats:** Visitors preparing for international travel who want respectful context on local etiquette, greetings, cuisine, and festivals.
- **Language & Heritage Learners:** Learners connecting vocabulary and cultural phrases with pronunciation, origin, and real-world cultural significance.
- **Educators & Quiz Enthusiasts:** Teachers and trivia fans looking for an offline, structured way to explore and test cultural knowledge across regions.
