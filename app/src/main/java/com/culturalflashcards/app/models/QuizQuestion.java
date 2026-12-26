package com.culturalflashcards.app.models;

import java.util.List;

/**
 * Represents a multiple-choice quiz question derived from cultural flashcards.
 */
public class QuizQuestion {

    private final long flashcardId;
    private final String prompt;
    private final String hint;
    private final List<String> options;
    private final int correctOptionIndex;
    private final String explanation;

    public QuizQuestion(long flashcardId, String prompt, String hint,
                        List<String> options, int correctOptionIndex, String explanation) {
        this.flashcardId = flashcardId;
        this.prompt = prompt;
        this.hint = hint;
        this.options = options;
        this.correctOptionIndex = correctOptionIndex;
        this.explanation = explanation;
    }

    public long getFlashcardId() {
        return flashcardId;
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

    public String getExplanation() {
        return explanation;
    }

    public boolean isCorrect(int selectedIndex) {
        return selectedIndex == correctOptionIndex;
    }
}
