package com.culturalflashcards.app.utilities;

import android.content.Context;
import android.content.SharedPreferences;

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
}
