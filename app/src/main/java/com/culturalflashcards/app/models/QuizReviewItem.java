package com.culturalflashcards.app.models;

/**
 * Captures a single answered question for the post-quiz Review Answers list.
 */
public class QuizReviewItem {

    private final int questionNumber;
    private final String question;
    private final String selectedAnswer;
    private final String correctAnswer;
    private final String explanation;
    private final boolean correct;

    public QuizReviewItem(int questionNumber, String question, String selectedAnswer,
                          String correctAnswer, String explanation, boolean correct) {
        this.questionNumber = questionNumber;
        this.question = question;
        this.selectedAnswer = selectedAnswer;
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
        this.correct = correct;
    }

    public int getQuestionNumber() {
        return questionNumber;
    }

    public String getQuestion() {
        return question;
    }

    public String getSelectedAnswer() {
        return selectedAnswer;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public String getExplanation() {
        return explanation;
    }

    public boolean isCorrect() {
        return correct;
    }
}
