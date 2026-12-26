package com.culturalflashcards.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.adapters.QuizOptionAdapter;
import com.culturalflashcards.app.databinding.FragmentQuizBinding;
import com.culturalflashcards.app.models.CultureCategory;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.models.QuizQuestion;
import com.culturalflashcards.app.utilities.UiUtils;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive Quiz section featuring an introduction/setup screen (category, difficulty,
 * question count, instructions) followed by the active multiple-choice quiz and score summary.
 */
public class QuizFragment extends BaseFragment<FragmentQuizBinding> {

    private static final int DEFAULT_QUESTION_COUNT = 5;

    private QuizOptionAdapter optionAdapter;
    private final List<QuizQuestion> questions = new ArrayList<>();
    private int currentIndex;
    private int score;
    private boolean answeredCurrentQuestion;
    private long selectedCategoryId;
    private int selectedDifficulty;
    private int selectedQuestionCount = DEFAULT_QUESTION_COUNT;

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

        getBinding().btnStartQuiz.setOnClickListener(v -> startNewQuiz());
        getBinding().btnQuizNext.setOnClickListener(v -> moveToNextQuestion());
        getBinding().btnQuizRestart.setOnClickListener(v -> startNewQuiz());
        getBinding().btnQuizChangeSetup.setOnClickListener(v -> showSetupScreen());
        getBinding().btnQuizResultSetup.setOnClickListener(v -> showSetupScreen());

        buildSetupChips();
        updateAvailableCardsBadge();
        showSetupScreen();
    }

    @Override
    public void onTabSelected() {
        if (isBindingAvailable() && getBinding().layoutQuizSetup.getVisibility() == View.VISIBLE) {
            updateAvailableCardsBadge();
        }
    }

    @Override
    public void onTabReselected() {
        if (isBindingAvailable()) {
            getBinding().scrollQuiz.smoothScrollTo(0, 0);
        }
    }

    private void buildSetupChips() {
        getBinding().chipGroupQuizCategory.removeAllViews();
        addCategoryChip(0L, getString(R.string.flashcard_filter_all));
        for (CultureCategory category : getRepository().getCategories()) {
            addCategoryChip(category.getId(), category.getName());
        }

        getBinding().chipGroupQuizDifficulty.removeAllViews();
        addDifficultyChip(0, getString(R.string.flashcard_difficulty_all));
        addDifficultyChip(Flashcard.DIFFICULTY_EASY, getString(R.string.flashcard_difficulty_easy));
        addDifficultyChip(Flashcard.DIFFICULTY_MEDIUM, getString(R.string.flashcard_difficulty_medium));
        addDifficultyChip(Flashcard.DIFFICULTY_HARD, getString(R.string.flashcard_difficulty_hard));

        getBinding().chipGroupQuizCount.removeAllViews();
        addQuestionCountChip(5, getString(R.string.quiz_count_5));
        addQuestionCountChip(10, getString(R.string.quiz_count_10));
        addQuestionCountChip(15, getString(R.string.quiz_count_15));
    }

    private void addCategoryChip(long categoryId, String label) {
        Chip chip = createStyledChip(label, categoryId == selectedCategoryId);
        chip.setOnClickListener(v -> {
            selectedCategoryId = categoryId;
            updateAvailableCardsBadge();
        });
        getBinding().chipGroupQuizCategory.addView(chip);
    }

    private void addDifficultyChip(int difficulty, String label) {
        Chip chip = createStyledChip(label, difficulty == selectedDifficulty);
        chip.setOnClickListener(v -> {
            selectedDifficulty = difficulty;
            updateAvailableCardsBadge();
        });
        getBinding().chipGroupQuizDifficulty.addView(chip);
    }

    private void addQuestionCountChip(int count, String label) {
        Chip chip = createStyledChip(label, count == selectedQuestionCount);
        chip.setOnClickListener(v -> selectedQuestionCount = count);
        getBinding().chipGroupQuizCount.addView(chip);
    }

    private Chip createStyledChip(String label, boolean checked) {
        Chip chip = new Chip(requireContext());
        chip.setText(label);
        chip.setCheckable(true);
        chip.setChecked(checked);
        chip.setCheckedIconVisible(false);
        chip.setChipBackgroundColorResource(R.color.chip_bg_selector);
        chip.setTextColor(ContextCompat.getColorStateList(requireContext(), R.color.chip_text_selector));
        chip.setChipStrokeColorResource(R.color.chip_stroke_selector);
        chip.setChipStrokeWidthResource(R.dimen.stroke_hairline);
        return chip;
    }

    private void updateAvailableCardsBadge() {
        if (!isBindingAvailable()) {
            return;
        }
        int available = getRepository().countQuizQuestions(selectedCategoryId, selectedDifficulty);
        getBinding().tvQuizAvailableCount.setText(available + " questions ready");
        getBinding().btnStartQuiz.setEnabled(available > 0);
        getBinding().btnStartQuiz.setAlpha(available > 0 ? 1f : 0.5f);
    }

    private void showSetupScreen() {
        if (!isBindingAvailable()) {
            return;
        }
        updateAvailableCardsBadge();
        getBinding().layoutQuizSetup.setVisibility(View.VISIBLE);
        getBinding().layoutQuizContent.setVisibility(View.GONE);
        getBinding().cardQuizResult.setVisibility(View.GONE);
        getBinding().scrollQuiz.smoothScrollTo(0, 0);
    }

    private void startNewQuiz() {
        if (!isBindingAvailable()) {
            return;
        }
        questions.clear();
        questions.addAll(getRepository().buildQuizQuestions(
                selectedCategoryId, selectedDifficulty, selectedQuestionCount));
        currentIndex = 0;
        score = 0;

        if (questions.isEmpty()) {
            UiUtils.showSnackbar(getBinding().getRoot(), getString(R.string.quiz_no_matching_cards));
            return;
        }

        getBinding().layoutQuizSetup.setVisibility(View.GONE);
        getBinding().cardQuizResult.setVisibility(View.GONE);
        getBinding().layoutQuizContent.setVisibility(View.VISIBLE);
        renderCurrentQuestion();
    }

    private void renderCurrentQuestion() {
        answeredCurrentQuestion = false;
        QuizQuestion question = questions.get(currentIndex);
        int total = questions.size();
        int displayNumber = currentIndex + 1;

        getBinding().tvQuestionCounter.setText("Question " + displayNumber + " of " + total);
        getBinding().tvQuizLiveScore.setText("Score: " + score + " / " + total);
        getBinding().progressQuiz.setMax(total);
        getBinding().progressQuiz.setProgress(displayNumber);

        getBinding().tvQuestionHint.setText(question.getHint());
        getBinding().tvQuestionPrompt.setText(question.getPrompt());
        optionAdapter.submitOptions(question.getOptions());

        getBinding().cardQuizFeedback.setVisibility(View.GONE);
        getBinding().btnQuizNext.setVisibility(View.GONE);
    }

    private void handleAnswerSelected(int selectedIndex) {
        if (answeredCurrentQuestion || currentIndex < 0 || currentIndex >= questions.size()) {
            return;
        }
        answeredCurrentQuestion = true;

        QuizQuestion question = questions.get(currentIndex);
        boolean correct = question.isCorrect(selectedIndex);
        if (correct) {
            score++;
        }

        getBinding().tvQuizLiveScore.setText("Score: " + score + " / " + questions.size());
        optionAdapter.revealAnswer(selectedIndex, question.getCorrectOptionIndex());

        if (correct) {
            getBinding().tvQuizFeedbackStatus.setText(R.string.quiz_correct_prefix);
            getBinding().tvQuizFeedbackStatus.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.status_on_success_container));
            getBinding().cardQuizFeedback.setCardBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.status_success_container));
            getBinding().cardQuizFeedback.setStrokeColor(
                    ContextCompat.getColor(requireContext(), R.color.status_success));
        } else {
            getBinding().tvQuizFeedbackStatus.setText(
                    getString(R.string.quiz_incorrect_prefix) + question.getCorrectAnswer());
            getBinding().tvQuizFeedbackStatus.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.status_on_error_container));
            getBinding().cardQuizFeedback.setCardBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.status_error_container));
            getBinding().cardQuizFeedback.setStrokeColor(
                    ContextCompat.getColor(requireContext(), R.color.status_error));
        }

        getBinding().tvQuizFeedback.setText(question.getExplanation());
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
