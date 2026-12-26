package com.culturalflashcards.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.adapters.QuizOptionAdapter;
import com.culturalflashcards.app.databinding.FragmentQuizBinding;
import com.culturalflashcards.app.models.QuizQuestion;
import com.culturalflashcards.app.utilities.UiUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive multiple-choice quiz generated from the stored cultural flashcards.
 */
public class QuizFragment extends BaseFragment<FragmentQuizBinding> {

    private static final int QUIZ_LENGTH = 5;

    private QuizOptionAdapter optionAdapter;
    private final List<QuizQuestion> questions = new ArrayList<>();
    private int currentIndex;
    private int score;

    @NonNull
    @Override
    protected FragmentQuizBinding inflateBinding(@NonNull LayoutInflater inflater,
                                                 @Nullable ViewGroup container) {
        return FragmentQuizBinding.inflate(inflater, container, false);
    }

    @Override
    protected void setupViews(@NonNull View view, @Nullable Bundle savedInstanceState) {
        optionAdapter = new QuizOptionAdapter(this::handleAnswerSelected);
        getBinding().rvQuizOptions.setLayoutManager(new LinearLayoutManager(requireContext()));
        getBinding().rvQuizOptions.setAdapter(optionAdapter);

        getBinding().btnQuizNext.setOnClickListener(v -> moveToNextQuestion());
        getBinding().btnQuizRestart.setOnClickListener(v -> startNewQuiz());

        startNewQuiz();
    }

    private void startNewQuiz() {
        if (!isBindingAvailable()) {
            return;
        }
        questions.clear();
        questions.addAll(getRepository().buildQuizQuestions(QUIZ_LENGTH));
        currentIndex = 0;
        score = 0;

        if (questions.isEmpty()) {
            getBinding().layoutQuizContent.setVisibility(View.GONE);
            getBinding().cardQuizResult.setVisibility(View.GONE);
            getBinding().tvQuizEmpty.setVisibility(View.VISIBLE);
            return;
        }

        getBinding().tvQuizEmpty.setVisibility(View.GONE);
        getBinding().cardQuizResult.setVisibility(View.GONE);
        getBinding().layoutQuizContent.setVisibility(View.VISIBLE);
        renderCurrentQuestion();
    }

    private void renderCurrentQuestion() {
        QuizQuestion question = questions.get(currentIndex);
        int total = questions.size();
        int displayNumber = currentIndex + 1;

        getBinding().tvQuestionCounter.setText("Question " + displayNumber + " of " + total);
        getBinding().progressQuiz.setMax(total);
        getBinding().progressQuiz.setProgress(displayNumber);

        getBinding().tvQuestionHint.setText(question.getHint());
        getBinding().tvQuestionPrompt.setText(question.getPrompt());
        optionAdapter.submitOptions(question.getOptions());

        getBinding().cardQuizFeedback.setVisibility(View.GONE);
        getBinding().btnQuizNext.setVisibility(View.GONE);
    }

    private void handleAnswerSelected(int selectedIndex) {
        QuizQuestion question = questions.get(currentIndex);
        boolean correct = question.isCorrect(selectedIndex);
        if (correct) {
            score++;
        }

        optionAdapter.revealAnswer(selectedIndex, question.getCorrectOptionIndex());

        String prefix = getString(correct ? R.string.quiz_correct_prefix : R.string.quiz_incorrect_prefix);
        getBinding().tvQuizFeedback.setText(prefix + question.getExplanation());
        getBinding().cardQuizFeedback.setVisibility(View.VISIBLE);

        boolean isLast = currentIndex == questions.size() - 1;
        getBinding().btnQuizNext.setText(isLast ? R.string.quiz_finish : R.string.quiz_next);
        getBinding().btnQuizNext.setVisibility(View.VISIBLE);
    }

    private void moveToNextQuestion() {
        if (currentIndex < questions.size() - 1) {
            currentIndex++;
            renderCurrentQuestion();
        } else {
            showQuizResults();
        }
    }

    private void showQuizResults() {
        int total = questions.size();
        int percent = Math.round((score * 100f) / total);
        getRepository().recordQuizResult(score, total);

        getBinding().layoutQuizContent.setVisibility(View.GONE);
        getBinding().cardQuizResult.setVisibility(View.VISIBLE);
        getBinding().tvQuizScore.setText(
                UiUtils.formatRatio(score, total) + " correct (" + UiUtils.formatPercent(percent) + ")");
    }
}
