package com.culturalflashcards.app.models;

/**
 * Aggregated user study metrics displayed on Home and Profile.
 */
public class UserProgress {

    private int totalCards;
    private int viewedCards;
    private int masteredCards;
    private int bookmarkedCards;
    private int streakDays;
    private int quizzesCompleted;
    private int correctAnswers;
    private int totalAnswers;
    private long lastStudyTimestamp;

    public UserProgress() {
    }

    public UserProgress(int totalCards, int masteredCards, int bookmarkedCards,
                        int streakDays, int quizzesCompleted, int correctAnswers,
                        int totalAnswers, long lastStudyTimestamp) {
        this(totalCards, 0, masteredCards, bookmarkedCards, streakDays,
                quizzesCompleted, correctAnswers, totalAnswers, lastStudyTimestamp);
    }

    public UserProgress(int totalCards, int viewedCards, int masteredCards, int bookmarkedCards,
                        int streakDays, int quizzesCompleted, int correctAnswers,
                        int totalAnswers, long lastStudyTimestamp) {
        this.totalCards = totalCards;
        this.viewedCards = viewedCards;
        this.masteredCards = masteredCards;
        this.bookmarkedCards = bookmarkedCards;
        this.streakDays = streakDays;
        this.quizzesCompleted = quizzesCompleted;
        this.correctAnswers = correctAnswers;
        this.totalAnswers = totalAnswers;
        this.lastStudyTimestamp = lastStudyTimestamp;
    }

    public int getTotalCards() {
        return totalCards;
    }

    public void setTotalCards(int totalCards) {
        this.totalCards = totalCards;
    }

    public int getViewedCards() {
        return viewedCards;
    }

    public void setViewedCards(int viewedCards) {
        this.viewedCards = viewedCards;
    }

    public int getMasteredCards() {
        return masteredCards;
    }

    public void setMasteredCards(int masteredCards) {
        this.masteredCards = masteredCards;
    }

    public int getBookmarkedCards() {
        return bookmarkedCards;
    }

    public void setBookmarkedCards(int bookmarkedCards) {
        this.bookmarkedCards = bookmarkedCards;
    }

    public int getStreakDays() {
        return streakDays;
    }

    public void setStreakDays(int streakDays) {
        this.streakDays = streakDays;
    }

    public int getQuizzesCompleted() {
        return quizzesCompleted;
    }

    public void setQuizzesCompleted(int quizzesCompleted) {
        this.quizzesCompleted = quizzesCompleted;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public void setCorrectAnswers(int correctAnswers) {
        this.correctAnswers = correctAnswers;
    }

    public int getTotalAnswers() {
        return totalAnswers;
    }

    public void setTotalAnswers(int totalAnswers) {
        this.totalAnswers = totalAnswers;
    }

    public long getLastStudyTimestamp() {
        return lastStudyTimestamp;
    }

    public void setLastStudyTimestamp(long lastStudyTimestamp) {
        this.lastStudyTimestamp = lastStudyTimestamp;
    }

    public int getIncorrectAnswers() {
        return Math.max(0, totalAnswers - correctAnswers);
    }

    public int getViewedPercent() {
        if (totalCards <= 0) {
            return 0;
        }
        return Math.min(100, Math.round((viewedCards * 100f) / totalCards));
    }

    public int getMasteryPercent() {
        if (totalCards <= 0) {
            return 0;
        }
        return Math.min(100, Math.round((masteredCards * 100f) / totalCards));
    }

    public int getQuizAccuracyPercent() {
        if (totalAnswers <= 0) {
            return 0;
        }
        return Math.min(100, Math.round((correctAnswers * 100f) / totalAnswers));
    }
}
