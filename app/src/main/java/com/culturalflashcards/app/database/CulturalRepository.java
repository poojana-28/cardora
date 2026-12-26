package com.culturalflashcards.app.database;

import android.content.Context;
import android.content.SharedPreferences;

import com.culturalflashcards.app.models.CultureCategory;
import com.culturalflashcards.app.models.DailyFact;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.models.LearnLesson;
import com.culturalflashcards.app.models.QuizQuestion;
import com.culturalflashcards.app.models.QuizResult;
import com.culturalflashcards.app.models.UserProgress;
import com.culturalflashcards.app.utilities.Constants;
import com.culturalflashcards.app.utilities.QuizEngine;
import com.culturalflashcards.app.utilities.SampleDataProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Single repository facade decoupling UI components from direct SQLite queries.
 */
public class CulturalRepository {

    private static volatile CulturalRepository instance;
    private final DatabaseHelper databaseHelper;
    private final QuizEngine quizEngine;
    private int dataVersion;

    private CulturalRepository(Context context) {
        Context appContext = context.getApplicationContext();
        this.databaseHelper = new DatabaseHelper(appContext);
        this.quizEngine = new QuizEngine();
        migrateLegacyPreferencesIfNeeded(appContext);
    }

    public static CulturalRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (CulturalRepository.class) {
                if (instance == null) {
                    instance = new CulturalRepository(context);
                }
            }
        }
        return instance;
    }

    /**
     * Migrates any legacy progress data stored in SharedPreferences into SQLite once.
     */
    private void migrateLegacyPreferencesIfNeeded(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        boolean hasLegacyData = prefs.contains(Constants.KEY_TOTAL_POINTS)
                || prefs.contains(Constants.KEY_COMPLETED_LESSONS)
                || prefs.contains(Constants.KEY_EXPLORED_CATEGORIES)
                || prefs.contains(Constants.KEY_LAST_CHALLENGE_DATE)
                || prefs.contains(Constants.KEY_PERFECT_QUIZ_ACHIEVED)
                || prefs.contains(Constants.KEY_UNLOCKED_ACHIEVEMENTS);
        if (!hasLegacyData) {
            return;
        }

        int legacyPoints = prefs.getInt(Constants.KEY_TOTAL_POINTS, 0);
        String legacyChallengeDate = prefs.getString(Constants.KEY_LAST_CHALLENGE_DATE, "");
        int legacyChallengePoints = prefs.getInt(Constants.KEY_LAST_CHALLENGE_POINTS, 0);
        if (legacyChallengeDate != null && !legacyChallengeDate.isEmpty()) {
            databaseHelper.recordDailyChallengeCompletion(legacyChallengeDate, 0, 3, legacyChallengePoints);
            int remainingPoints = legacyPoints - databaseHelper.getTotalPoints();
            if (remainingPoints > 0) {
                databaseHelper.addPoints(remainingPoints);
            }
        } else if (legacyPoints > 0 && databaseHelper.getTotalPoints() == 0) {
            databaseHelper.addPoints(legacyPoints);
        }

        Set<String> completedLessons = prefs.getStringSet(Constants.KEY_COMPLETED_LESSONS, null);
        if (completedLessons != null) {
            for (String idStr : completedLessons) {
                try {
                    databaseHelper.setLessonCompleted(Long.parseLong(idStr), true);
                } catch (NumberFormatException ignored) {
                }
            }
        }

        Set<String> exploredCategories = prefs.getStringSet(Constants.KEY_EXPLORED_CATEGORIES, null);
        if (exploredCategories != null) {
            for (String idStr : exploredCategories) {
                try {
                    databaseHelper.markCategoryExplored(Long.parseLong(idStr));
                } catch (NumberFormatException ignored) {
                }
            }
        }

        if (prefs.getBoolean(Constants.KEY_PERFECT_QUIZ_ACHIEVED, false)) {
            databaseHelper.markPerfectQuizAchieved();
        }

        Set<String> unlockedAchievements = prefs.getStringSet(Constants.KEY_UNLOCKED_ACHIEVEMENTS, null);
        if (unlockedAchievements != null) {
            for (String badgeId : unlockedAchievements) {
                databaseHelper.unlockAchievement(badgeId, badgeId, "");
            }
        }

        prefs.edit()
                .remove(Constants.KEY_TOTAL_POINTS)
                .remove(Constants.KEY_LAST_CHALLENGE_DATE)
                .remove(Constants.KEY_LAST_CHALLENGE_POINTS)
                .remove(Constants.KEY_CHALLENGES_COMPLETED)
                .remove(Constants.KEY_COMPLETED_LESSONS)
                .remove(Constants.KEY_EXPLORED_CATEGORIES)
                .remove(Constants.KEY_PERFECT_QUIZ_ACHIEVED)
                .remove(Constants.KEY_UNLOCKED_ACHIEVEMENTS)
                .apply();
    }

    public List<CultureCategory> getCategories() {
        return databaseHelper.getAllCategoriesWithStats();
    }

    public CultureCategory getCategoryById(long categoryId) {
        return databaseHelper.getCategoryById(categoryId);
    }

    public List<Flashcard> getAllFlashcards() {
        return databaseHelper.getAllFlashcards();
    }

    public List<Flashcard> getFlashcardsByCategory(long categoryId) {
        return databaseHelper.getFlashcardsByCategory(categoryId);
    }

    public Flashcard getFlashcardById(long flashcardId) {
        return databaseHelper.getFlashcardById(flashcardId);
    }

    public List<Flashcard> getBookmarkedFlashcards() {
        return databaseHelper.getBookmarkedFlashcards();
    }

    public boolean isBookmarked(long flashcardId) {
        return databaseHelper.isBookmarked(flashcardId);
    }

    public int getBookmarkCount() {
        return databaseHelper.getBookmarkCount();
    }

    /**
     * Filters flashcards by category/saved state, difficulty level (0 = any), and search query.
     */
    public List<Flashcard> filterFlashcards(long categoryId, boolean savedOnly,
                                            int difficultyFilter, String query) {
        List<Flashcard> base;
        if (savedOnly) {
            base = databaseHelper.getBookmarkedFlashcards();
        } else if (categoryId > 0) {
            base = databaseHelper.getFlashcardsByCategory(categoryId);
        } else {
            base = databaseHelper.getAllFlashcards();
        }

        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        if (difficultyFilter <= 0 && normalizedQuery.isEmpty()) {
            return base;
        }

        List<Flashcard> filtered = new ArrayList<>();
        for (Flashcard card : base) {
            if (difficultyFilter > 0 && card.getDifficulty() != difficultyFilter) {
                continue;
            }
            if (!normalizedQuery.isEmpty()) {
                boolean matches = containsIgnoreCase(card.getQuestion(), normalizedQuery)
                        || containsIgnoreCase(card.getShortAnswer(), normalizedQuery)
                        || containsIgnoreCase(card.getOrigin(), normalizedQuery)
                        || containsIgnoreCase(card.getCategoryName(), normalizedQuery);
                if (!matches) {
                    continue;
                }
            }
            filtered.add(card);
        }
        return filtered;
    }

    private boolean containsIgnoreCase(String value, String lowerQuery) {
        return value != null && value.toLowerCase().contains(lowerQuery);
    }

    public long addFlashcard(Flashcard flashcard) {
        long id = databaseHelper.insertFlashcard(flashcard);
        if (id > 0) {
            dataVersion++;
        }
        return id;
    }

    public boolean updateFlashcard(Flashcard flashcard) {
        boolean updated = databaseHelper.updateFlashcard(flashcard);
        if (updated) {
            dataVersion++;
        }
        return updated;
    }

    public boolean deleteFlashcard(long flashcardId) {
        boolean deleted = databaseHelper.deleteFlashcard(flashcardId);
        if (deleted) {
            dataVersion++;
        }
        return deleted;
    }

    public boolean toggleMastered(long flashcardId, boolean mastered) {
        boolean updated = databaseHelper.updateMastered(flashcardId, mastered);
        if (updated) {
            dataVersion++;
        }
        return updated;
    }

    public boolean toggleBookmarked(long flashcardId, boolean bookmarked) {
        boolean updated = databaseHelper.updateBookmarked(flashcardId, bookmarked);
        if (updated) {
            dataVersion++;
        }
        return updated;
    }

    public boolean markFlashcardViewed(long flashcardId) {
        boolean updated = databaseHelper.markFlashcardViewed(flashcardId);
        if (updated) {
            dataVersion++;
        }
        return updated;
    }

    public UserProgress getUserProgress() {
        return databaseHelper.getUserProgress();
    }

    public int getTotalPoints() {
        return databaseHelper.getTotalPoints();
    }

    public void markPerfectQuizAchieved() {
        databaseHelper.markPerfectQuizAchieved();
        dataVersion++;
    }

    public boolean hasPerfectQuizAchieved() {
        return databaseHelper.hasPerfectQuizAchieved();
    }

    public boolean isLessonCompleted(long lessonId) {
        return databaseHelper.isLessonCompleted(lessonId);
    }

    public void setLessonCompleted(long lessonId, boolean completed) {
        databaseHelper.setLessonCompleted(lessonId, completed);
        dataVersion++;
    }

    public Set<Long> getCompletedLessonIds() {
        return databaseHelper.getCompletedLessonIds();
    }

    public int getCompletedLessonsCount() {
        return databaseHelper.getCompletedLessonsCount();
    }

    public void markCategoryExplored(long categoryId) {
        databaseHelper.markCategoryExplored(categoryId);
    }

    public int getExploredCategoriesCount() {
        return databaseHelper.getExploredCategoriesCount();
    }

    public boolean isDailyChallengeCompleted(String dateKey) {
        return databaseHelper.isDailyChallengeCompleted(dateKey);
    }

    public int getDailyChallengePointsForDate(String dateKey) {
        return databaseHelper.getDailyChallengePointsForDate(dateKey);
    }

    public int getChallengesCompletedCount() {
        return databaseHelper.getChallengesCompletedCount();
    }

    public boolean recordDailyChallengeCompletion(String dateKey, int correctCount,
                                                  int totalQuestions, int earnedPoints) {
        boolean recorded = databaseHelper.recordDailyChallengeCompletion(
                dateKey, correctCount, totalQuestions, earnedPoints);
        if (recorded) {
            dataVersion++;
        }
        return recorded;
    }

    public boolean isAchievementUnlocked(String achievementId) {
        return databaseHelper.isAchievementUnlocked(achievementId);
    }

    public boolean unlockAchievement(String achievementId, String title, String description) {
        boolean unlocked = databaseHelper.unlockAchievement(achievementId, title, description);
        if (unlocked) {
            dataVersion++;
        }
        return unlocked;
    }

    public void recordQuizResult(int correct, int total) {
        databaseHelper.recordQuizResult(correct, total);
        dataVersion++;
    }

    public long recordQuizResult(String categoryName, String difficultyLabel,
                                 int correct, int total) {
        long id = databaseHelper.recordQuizResult(categoryName, difficultyLabel, correct, total);
        dataVersion++;
        return id;
    }

    public List<QuizResult> getRecentQuizResults(int limit) {
        return databaseHelper.getRecentQuizResults(limit);
    }

    public int getDataVersion() {
        return dataVersion;
    }

    public void resetStudyProgress() {
        databaseHelper.resetStudyProgress();
        dataVersion++;
    }

    public List<LearnLesson> getLessons() {
        return SampleDataProvider.getStarterLessons();
    }

    public DailyFact getDailyFact() {
        return SampleDataProvider.getDailyFactOfTheDay();
    }

    public List<Flashcard> getFeaturedFlashcards(int limit) {
        List<Flashcard> all = databaseHelper.getAllFlashcards();
        if (all.size() <= limit) {
            return all;
        }
        return new ArrayList<>(all.subList(0, limit));
    }

    public Flashcard getNextUnmasteredFlashcard() {
        for (Flashcard card : databaseHelper.getAllFlashcards()) {
            if (!card.isMastered()) {
                return card;
            }
        }
        return null;
    }

    public int countQuizQuestions(long categoryId, int difficultyFilter) {
        return quizEngine.countMatchingQuestions(categoryId, difficultyFilter);
    }

    /**
     * Generates a shuffled list of multiple-choice questions from the quiz engine.
     */
    public List<QuizQuestion> buildQuizQuestions(int maxQuestions) {
        return buildQuizQuestions(0L, 0, maxQuestions);
    }

    /**
     * Generates a randomized quiz session filtered by category (0 = all)
     * and difficulty level (0 = any) without duplicate questions.
     */
    public List<QuizQuestion> buildQuizQuestions(long categoryId, int difficultyFilter, int maxQuestions) {
        return quizEngine.createQuizSession(categoryId, difficultyFilter, maxQuestions);
    }
}
