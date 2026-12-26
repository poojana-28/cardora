package com.culturalflashcards.app.models;

import java.util.Collections;
import java.util.List;

/**
 * Represents a multiple-choice cultural quiz question with category, difficulty,
 * four options, correct answer index, and a short educational explanation.
 */
public class QuizQuestion {

    private final long id;
    private final long categoryId;
    private final String categoryName;
    private final int difficulty;
    private final String prompt;
    private final String hint;
    private final List<String> options;
    private final int correctOptionIndex;
    private final String explanation;

    public QuizQuestion(long flashcardId, String prompt, String hint,
                        List<String> options, int correctOptionIndex, String explanation) {
        this(flashcardId, 0L, "", Flashcard.DIFFICULTY_EASY,
                prompt, hint, options, correctOptionIndex, explanation);
    }

    public QuizQuestion(long id, long categoryId, String categoryName, int difficulty,
                        String prompt, String hint, List<String> options,
                        int correctOptionIndex, String explanation) {
        this.id = id;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.difficulty = difficulty;
        this.prompt = prompt;
        this.hint = hint;
        this.options = options == null ? Collections.emptyList() : Collections.unmodifiableList(options);
        this.correctOptionIndex = correctOptionIndex;
        this.explanation = explanation;
    }

    public long getId() {
        return id;
    }

    public long getFlashcardId() {
        return id;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public String getDifficultyLabel() {
        if (difficulty == Flashcard.DIFFICULTY_HARD) {
            return "Hard";
        }
        if (difficulty == Flashcard.DIFFICULTY_MEDIUM) {
            return "Medium";
        }
        return "Easy";
    }

    public String getQuestion() {
        return prompt;
    }

    public String getPrompt() {
        return prompt;
    }

    public String getHint() {
        return hint;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }

    public String getCorrectAnswer() {
        if (correctOptionIndex >= 0 && correctOptionIndex < options.size()) {
            return options.get(correctOptionIndex);
        }
        return "";
    }

    public String getExplanation() {
        return explanation;
    }

    public boolean isCorrect(int selectedIndex) {
        return selectedIndex == correctOptionIndex;
    }
}
