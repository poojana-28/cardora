package com.culturalflashcards.app.models;

/**
 * Represents an unlockable cultural learning badge and its current progress.
 */
public class Achievement {

    private final String id;
    private final String title;
    private final String description;
    private final String progressLabel;
    private final boolean unlocked;

    public Achievement(String id, String title, String description,
                       String progressLabel, boolean unlocked) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.progressLabel = progressLabel;
        this.unlocked = unlocked;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getProgressLabel() {
        return progressLabel;
    }

    public boolean isUnlocked() {
        return unlocked;
    }
}
