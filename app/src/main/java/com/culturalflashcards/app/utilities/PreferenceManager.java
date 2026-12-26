package com.culturalflashcards.app.utilities;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

/**
 * Lightweight wrapper over SharedPreferences for user settings.
 */
public class PreferenceManager {

    private final SharedPreferences preferences;

    public PreferenceManager(Context context) {
        this.preferences = context.getApplicationContext()
                .getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getLearnerName() {
        return preferences.getString(Constants.KEY_LEARNER_NAME, Constants.DEFAULT_LEARNER_NAME);
    }

    public void setLearnerName(String name) {
        preferences.edit().putString(Constants.KEY_LEARNER_NAME, name).apply();
    }

    public int getDailyGoal() {
        return preferences.getInt(Constants.KEY_DAILY_GOAL, Constants.DEFAULT_DAILY_GOAL);
    }

    public void setDailyGoal(int goal) {
        preferences.edit().putInt(Constants.KEY_DAILY_GOAL, Math.max(1, goal)).apply();
    }

    public boolean isDarkModeEnabled() {
        return preferences.getBoolean(Constants.KEY_DARK_MODE, false);
    }

    public void setDarkModeEnabled(boolean enabled) {
        preferences.edit().putBoolean(Constants.KEY_DARK_MODE, enabled).apply();
    }

    public boolean isShowPronunciationEnabled() {
        return preferences.getBoolean(Constants.KEY_SHOW_PRONUNCIATION, true);
    }

    public void setShowPronunciationEnabled(boolean enabled) {
        preferences.edit().putBoolean(Constants.KEY_SHOW_PRONUNCIATION, enabled).apply();
    }

    public int getTotalPoints() {
        return preferences.getInt(Constants.KEY_TOTAL_POINTS, 0);
    }

    public String getLastChallengeDate() {
        return preferences.getString(Constants.KEY_LAST_CHALLENGE_DATE, "");
    }

    public int getLastChallengePoints() {
        return preferences.getInt(Constants.KEY_LAST_CHALLENGE_POINTS, 0);
    }

    public int getChallengesCompletedCount() {
        return preferences.getInt(Constants.KEY_CHALLENGES_COMPLETED, 0);
    }

    public boolean isLessonCompleted(long lessonId) {
        Set<String> completed = preferences.getStringSet(Constants.KEY_COMPLETED_LESSONS, null);
        return completed != null && completed.contains(String.valueOf(lessonId));
    }

    public void setLessonCompleted(long lessonId, boolean isCompleted) {
        Set<String> existing = preferences.getStringSet(Constants.KEY_COMPLETED_LESSONS, null);
        Set<String> updated = existing == null ? new HashSet<>() : new HashSet<>(existing);
        String key = String.valueOf(lessonId);
        if (isCompleted) {
            updated.add(key);
        } else {
            updated.remove(key);
        }
        preferences.edit().putStringSet(Constants.KEY_COMPLETED_LESSONS, updated).apply();
    }

    public int getCompletedLessonsCount() {
        Set<String> completed = preferences.getStringSet(Constants.KEY_COMPLETED_LESSONS, null);
        return completed == null ? 0 : completed.size();
    }

    public void resetLearningAndChallengeProgress() {
        preferences.edit()
                .remove(Constants.KEY_COMPLETED_LESSONS)
                .remove(Constants.KEY_LAST_CHALLENGE_DATE)
                .remove(Constants.KEY_LAST_CHALLENGE_POINTS)
                .putInt(Constants.KEY_TOTAL_POINTS, 0)
                .putInt(Constants.KEY_CHALLENGES_COMPLETED, 0)
                .apply();
    }

    /**
     * Atomically records daily challenge completion if not already claimed for dateKey.
     * Returns true if reward was newly recorded, false if already claimed for dateKey.
     */
    public boolean recordDailyChallengeCompletion(String dateKey, int earnedPoints) {
        if (dateKey == null || dateKey.equals(getLastChallengeDate())) {
            return false;
        }
        int updatedTotal = getTotalPoints() + Math.max(0, earnedPoints);
        int updatedCount = getChallengesCompletedCount() + 1;
        preferences.edit()
                .putString(Constants.KEY_LAST_CHALLENGE_DATE, dateKey)
                .putInt(Constants.KEY_LAST_CHALLENGE_POINTS, Math.max(0, earnedPoints))
                .putInt(Constants.KEY_TOTAL_POINTS, updatedTotal)
                .putInt(Constants.KEY_CHALLENGES_COMPLETED, updatedCount)
                .apply();
        return true;
    }
}
