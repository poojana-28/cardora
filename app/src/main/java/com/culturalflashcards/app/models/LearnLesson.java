package com.culturalflashcards.app.models;

/**
 * Represents a short structured lesson displayed in the Learn section.
 */
public class LearnLesson {

    private final long id;
    private final long categoryId;
    private final String title;
    private final String region;
    private final String summary;
    private final int estimatedMinutes;
    private final String level;

    public LearnLesson(long id, long categoryId, String title, String region,
                       String summary, int estimatedMinutes, String level) {
        this.id = id;
        this.categoryId = categoryId;
        this.title = title;
        this.region = region;
        this.summary = summary;
        this.estimatedMinutes = estimatedMinutes;
        this.level = level;
    }

    public long getId() {
        return id;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public String getTitle() {
        return title;
    }

    public String getRegion() {
        return region;
    }

    public String getSummary() {
        return summary;
    }

    public int getEstimatedMinutes() {
        return estimatedMinutes;
    }

    public String getLevel() {
        return level;
    }
}
