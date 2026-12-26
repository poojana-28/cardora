package com.culturalflashcards.app.models;

/**
 * Represents a completed quiz attempt persisted locally for performance tracking.
 */
public class QuizResult {

    private final long id;
    private final String categoryName;
    private final String difficultyLabel;
    private final int totalQuestions;
    private final int correctAnswers;
    private final int incorrectAnswers;
    private final int accuracyPercent;
    private final long completedAt;

    public QuizResult(long id, String categoryName, String difficultyLabel,
                      int totalQuestions, int correctAnswers, int incorrectAnswers,
                      int accuracyPercent, long completedAt) {
        this.id = id;
        this.categoryName = categoryName;
        this.difficultyLabel = difficultyLabel;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.incorrectAnswers = incorrectAnswers;
        this.accuracyPercent = accuracyPercent;
        this.completedAt = completedAt;
    }

    public long getId() {
        return id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getDifficultyLabel() {
        return difficultyLabel;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public int getIncorrectAnswers() {
        return incorrectAnswers;
    }

    public int getAccuracyPercent() {
        return accuracyPercent;
    }

    public long getCompletedAt() {
        return completedAt;
    }
}
