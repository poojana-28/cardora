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
import com.culturalflashcards.app.adapters.QuizReviewAdapter;
import com.culturalflashcards.app.databinding.FragmentQuizBinding;
import com.culturalflashcards.app.models.CultureCategory;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.models.QuizQuestion;
import com.culturalflashcards.app.models.QuizReviewItem;
import com.culturalflashcards.app.utilities.AchievementManager;
import com.culturalflashcards.app.utilities.Constants;
import com.culturalflashcards.app.utilities.NavigationHost;
import com.culturalflashcards.app.utilities.UiUtils;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive Quiz section featuring an introduction/setup screen, single-question
 * interactive quiz flow, and a professional result screen with score breakdown,
 * circular accuracy indicator, answer review, and local history persistence.
 */
public class QuizFragment extends BaseFragment<FragmentQuizBinding> {

    private static final int DEFAULT_QUESTION_COUNT = 5;

    private QuizOptionAdapter optionAdapter;
    private QuizReviewAdapter reviewAdapter;
    private final List<QuizQuestion> questions = new ArrayList<>();
    private final List<QuizReviewItem> reviewItems = new ArrayList<>();
    private int currentIndex;
    private int score;
    private boolean answeredCurrentQuestion;
    private long selectedCategoryId;
    private String selectedCategoryName = "All";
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

        reviewAdapter = new QuizReviewAdapter();
        getBinding().rvQuizReview.setLayoutManager(new LinearLayoutManager(requireContext()));
        getBinding().rvQuizReview.setAdapter(reviewAdapter);

        getBinding().btnStartQuiz.setOnClickListener(v -> startNewQuiz());
        getBinding().btnQuizNext.setOnClickListener(v -> moveToNextQuestion());
        getBinding().btnQuizRestart.setOnClickListener(v -> startNewQuiz());
        getBinding().btnQuizChangeSetup.setOnClickListener(v -> showSetupScreen());
        getBinding().btnQuizReview.setOnClickListener(v -> toggleReviewSection());
        getBinding().btnQuizReturnHome.setOnClickListener(v -> {
            if (getActivity() instanceof NavigationHost) {
                ((NavigationHost) getActivity()).navigateToSection(Constants.NAV_HOME);
            }
        });

        buildSetupChips();
        updateAvailableCardsBadge();
        showSetupScreen();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isBindingAvailable() && isVisible()) {
            onTabSelected();
        }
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
            selectedCategoryName = label;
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
        getBinding().layoutQuizResult.setVisibility(View.GONE);
        getBinding().scrollQuiz.smoothScrollTo(0, 0);
    }

    private void startNewQuiz() {
        if (!isBindingAvailable()) {
            return;
        }
        questions.clear();
        reviewItems.clear();
        questions.addAll(getRepository().buildQuizQuestions(
                selectedCategoryId, selectedDifficulty, selectedQuestionCount));
        currentIndex = 0;
        score = 0;

        if (questions.isEmpty()) {
            UiUtils.showSnackbar(getBinding().getRoot(), getString(R.string.quiz_no_matching_cards));
            return;
        }

        getBinding().layoutQuizSetup.setVisibility(View.GONE);
        getBinding().layoutQuizResult.setVisibility(View.GONE);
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

        String selectedText = selectedIndex >= 0 && selectedIndex < question.getOptions().size()
                ? question.getOptions().get(selectedIndex) : "";
        reviewItems.add(new QuizReviewItem(
                currentIndex + 1,
                question.getQuestion(),
                selectedText,
                question.getCorrectAnswer(),
                question.getExplanation(),
                correct
        ));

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
        int incorrect = Math.max(0, total - score);
        int accuracy = total > 0 ? Math.round((score * 100f) / total) : 0;

        getRepository().recordQuizResult(
                selectedCategoryName, getDifficultyLabel(selectedDifficulty), score, total);
        if (score == total && total > 0) {
            getRepository().markPerfectQuizAchieved();
        }
        AchievementManager.evaluateAndSync(
                getRepository().getUserProgress(), getRepository());

        getBinding().layoutQuizContent.setVisibility(View.GONE);
        getBinding().layoutQuizResult.setVisibility(View.VISIBLE);
        getBinding().layoutQuizReview.setVisibility(View.GONE);
        getBinding().btnQuizReview.setText(R.string.quiz_result_review);

        getBinding().progressResultAccuracy.setMax(100);
        getBinding().progressResultAccuracy.setProgress(accuracy);
        getBinding().tvResultAccuracyCenter.setText(UiUtils.formatPercent(accuracy));
        getBinding().tvQuizScore.setText("Score: " + UiUtils.formatRatio(score, total));
        getBinding().tvResultTotal.setText(String.valueOf(total));
        getBinding().tvResultCorrect.setText(String.valueOf(score));
        getBinding().tvResultIncorrect.setText(String.valueOf(incorrect));
        getBinding().tvResultPerformanceMsg.setText(resolvePerformanceMessage(accuracy));

        reviewAdapter.submitList(reviewItems);
        getBinding().scrollQuiz.smoothScrollTo(0, 0);
    }

    private void toggleReviewSection() {
        boolean visible = getBinding().layoutQuizReview.getVisibility() == View.VISIBLE;
        getBinding().layoutQuizReview.setVisibility(visible ? View.GONE : View.VISIBLE);
        getBinding().btnQuizReview.setText(visible
                ? R.string.quiz_result_review : R.string.quiz_result_hide_review);
    }

    private int resolvePerformanceMessage(int accuracy) {
        if (accuracy >= 90) {
            return R.string.quiz_perf_excellent;
        } else if (accuracy >= 75) {
            return R.string.quiz_perf_great;
        } else if (accuracy >= 50) {
            return R.string.quiz_perf_good;
        }
        return R.string.quiz_perf_keep_going;
    }

    private String getDifficultyLabel(int difficulty) {
        if (difficulty == Flashcard.DIFFICULTY_EASY) {
            return getString(R.string.flashcard_difficulty_easy);
        } else if (difficulty == Flashcard.DIFFICULTY_MEDIUM) {
            return getString(R.string.flashcard_difficulty_medium);
        } else if (difficulty == Flashcard.DIFFICULTY_HARD) {
            return getString(R.string.flashcard_difficulty_hard);
        }
        return getString(R.string.flashcard_difficulty_all);
    }
}
