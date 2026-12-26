package com.culturalflashcards.app.utilities;

/**
 * Application-wide constant values for database schema, preferences, and navigation.
 */
public final class Constants {

    // Database
    public static final String DATABASE_NAME = "cultural_flashcards.db";
    public static final int DATABASE_VERSION = 6;

    public static final String TABLE_CATEGORIES = "categories";
    public static final String TABLE_FLASHCARDS = "flashcards";
    public static final String TABLE_BOOKMARKS = "bookmarks";
    public static final String TABLE_PROGRESS = "user_progress";
    public static final String TABLE_QUIZ_HISTORY = "quiz_history";
    public static final String TABLE_DAILY_CHALLENGES = "daily_challenges";
    public static final String TABLE_ACHIEVEMENTS = "achievements";
    public static final String TABLE_COMPLETED_LESSONS = "completed_lessons";
    public static final String TABLE_EXPLORED_CATEGORIES = "explored_categories";

    // SharedPreferences
    public static final String PREFS_NAME = "cultural_flashcards_prefs";
    public static final String KEY_LEARNER_NAME = "learner_name";
    public static final String KEY_DAILY_GOAL = "daily_goal";
    public static final String KEY_DARK_MODE = "dark_mode";
    public static final String KEY_SHOW_PRONUNCIATION = "show_pronunciation";

    // Daily Challenge
    public static final String KEY_TOTAL_POINTS = "total_points";
    public static final String KEY_LAST_CHALLENGE_DATE = "last_challenge_date";
    public static final String KEY_LAST_CHALLENGE_POINTS = "last_challenge_points";
    public static final String KEY_CHALLENGES_COMPLETED = "challenges_completed";
    public static final String KEY_COMPLETED_LESSONS = "completed_lessons";
    public static final String KEY_EXPLORED_CATEGORIES = "explored_categories";
    public static final String KEY_PERFECT_QUIZ_ACHIEVED = "perfect_quiz_achieved";
    public static final String KEY_UNLOCKED_ACHIEVEMENTS = "unlocked_achievements";

    // Navigation tags
    public static final String NAV_HOME = "nav_home";
    public static final String NAV_FLASHCARDS = "nav_flashcards";
    public static final String NAV_QUIZ = "nav_quiz";
    public static final String NAV_LEARN = "nav_learn";
    public static final String NAV_PROFILE = "nav_profile";

    // Bundle arguments
    public static final String ARG_CATEGORY_ID = "arg_category_id";
    public static final String ARG_LESSON_ID = "arg_lesson_id";

    // Defaults
    public static final String DEFAULT_LEARNER_NAME = "Cultural Explorer";
    public static final int DEFAULT_DAILY_GOAL = 10;
    public static final long INVALID_ID = -1L;

    private Constants() {
        // Prevent instantiation
    }
}
