package com.culturalflashcards.app.models;

import java.util.Collections;
import java.util.List;

/**
 * Represents a structured educational cultural lesson displayed in the Learn section.
 */
public class LearnLesson {

    private final long id;
    private final long categoryId;
    private final String topicCategory;
    private final String iconKey;
    private final String title;
    private final String region;
    private final String summary;
    private final String overview;
    private final List<String> keyPoints;
    private final List<String> culturalExamples;
    private final String interestingInfo;
    private final List<Long> relatedLessonIds;
    private final String takeaway;
    private final int estimatedMinutes;
    private final String level;

    public LearnLesson(long id, long categoryId, String title, String region,
                       String summary, int estimatedMinutes, String level) {
        this(id, categoryId, region, "", title, region, summary, summary,
                Collections.emptyList(), Collections.emptyList(), "",
                Collections.emptyList(), "", estimatedMinutes, level);
    }

    public LearnLesson(long id, long categoryId, String topicCategory, String iconKey,
                       String title, String region, String summary, String overview,
                       List<String> keyPoints, List<String> culturalExamples,
                       String interestingInfo, List<Long> relatedLessonIds,
                       String takeaway, int estimatedMinutes, String level) {
        this.id = id;
        this.categoryId = categoryId;
        this.topicCategory = topicCategory;
        this.iconKey = iconKey;
        this.title = title;
        this.region = region;
        this.summary = summary;
        this.overview = overview;
        this.keyPoints = keyPoints == null ? Collections.emptyList() : Collections.unmodifiableList(keyPoints);
        this.culturalExamples = culturalExamples == null
                ? Collections.emptyList() : Collections.unmodifiableList(culturalExamples);
        this.interestingInfo = interestingInfo;
        this.relatedLessonIds = relatedLessonIds == null
                ? Collections.emptyList() : Collections.unmodifiableList(relatedLessonIds);
        this.takeaway = takeaway;
        this.estimatedMinutes = estimatedMinutes;
        this.level = level;
    }

    public long getId() {
        return id;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public String getTopicCategory() {
        return topicCategory;
    }

    public String getIconKey() {
        return iconKey;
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

    public String getOverview() {
        return overview;
    }

    public List<String> getKeyPoints() {
        return keyPoints;
    }

    public List<String> getCulturalExamples() {
        return culturalExamples;
    }

    public String getInterestingInfo() {
        return interestingInfo;
    }

    public List<Long> getRelatedLessonIds() {
        return relatedLessonIds;
    }

    public String getTakeaway() {
        return takeaway;
    }

    public int getEstimatedMinutes() {
        return estimatedMinutes;
    }

    public String getLevel() {
        return level;
    }
}
