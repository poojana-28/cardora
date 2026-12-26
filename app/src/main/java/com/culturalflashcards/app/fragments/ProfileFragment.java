package com.culturalflashcards.app.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.adapters.AchievementAdapter;
import com.culturalflashcards.app.adapters.QuizHistoryAdapter;
import com.culturalflashcards.app.databinding.FragmentProfileBinding;
import com.culturalflashcards.app.models.Achievement;
import com.culturalflashcards.app.models.QuizResult;
import com.culturalflashcards.app.models.UserProgress;
import com.culturalflashcards.app.utilities.AchievementManager;
import com.culturalflashcards.app.utilities.NavigationHost;
import com.culturalflashcards.app.utilities.UiUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/**
 * Profile section displaying learner info, learning statistics, challenge points,
 * achievement badges, bookmarked flashcards, learning history, completed quizzes,
 * application info, and progress reset with confirmation.
 */
public class ProfileFragment extends BaseFragment<FragmentProfileBinding> {

    private static final int QUIZ_HISTORY_LIMIT = 5;

    private AchievementAdapter achievementAdapter;
    private QuizHistoryAdapter quizHistoryAdapter;

    @NonNull
    @Override
    protected FragmentProfileBinding inflateBinding(@NonNull LayoutInflater inflater,
                                                    @Nullable ViewGroup container) {
        return FragmentProfileBinding.inflate(inflater, container, false);
    }

    @Override
    protected void setupViews(@NonNull View view, @Nullable Bundle savedInstanceState) {
        achievementAdapter = new AchievementAdapter();
        getBinding().rvAchievements.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        getBinding().rvAchievements.setAdapter(achievementAdapter);

        quizHistoryAdapter = new QuizHistoryAdapter();
        getBinding().rvProfileQuizHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        getBinding().rvProfileQuizHistory.setAdapter(quizHistoryAdapter);

        getBinding().btnEditProfile.setOnClickListener(v -> showEditProfileDialog());

        getBinding().switchPronunciation.setChecked(
                getPreferenceManager().isShowPronunciationEnabled());
        getBinding().switchPronunciation.setOnCheckedChangeListener((buttonView, isChecked) ->
                getPreferenceManager().setShowPronunciationEnabled(isChecked));

        getBinding().cardProfileSaved.setOnClickListener(v -> {
            if (getActivity() instanceof NavigationHost) {
                ((NavigationHost) getActivity()).openSavedFlashcards();
            }
        });

        getBinding().btnResetProgress.setOnClickListener(v -> showResetConfirmationDialog());

        refreshStats();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isBindingAvailable() && isVisible()) {
            refreshStats();
        }
    }

    @Override
    public void onTabSelected() {
        refreshStats();
    }

    @Override
    public void onTabReselected() {
        if (isBindingAvailable()) {
            getBinding().scrollProfile.smoothScrollTo(0, 0);
        }
    }

    private void showEditProfileDialog() {
        EditText input = new EditText(requireContext());
        input.setHint(R.string.profile_edit_name_hint);
        input.setSingleLine(true);
        input.setFilters(new android.text.InputFilter[]{
                new android.text.InputFilter.LengthFilter(40)
        });
        input.setText(getPreferenceManager().getLearnerName());
        int pad = getResources().getDimensionPixelSize(R.dimen.spacing_medium);
        input.setPadding(pad, pad, pad, pad);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.profile_edit_name)
                .setView(input)
                .setNegativeButton(R.string.profile_cancel, null)
                .setPositiveButton(R.string.profile_save, (dialog, which) -> {
                    String updated = input.getText() == null
                            ? "" : input.getText().toString().trim();
                    if (!TextUtils.isEmpty(updated)) {
                        getPreferenceManager().setLearnerName(updated);
                        refreshStats();
                    } else if (isBindingAvailable()) {
                        UiUtils.showSnackbar(getBinding().getRoot(),
                                getString(R.string.profile_name_empty_error));
                    }
                })
                .show();
    }

    private void showResetConfirmationDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.profile_reset_confirm_title)
                .setMessage(R.string.profile_reset_confirm_message)
                .setNegativeButton(R.string.profile_cancel, null)
                .setPositiveButton(R.string.profile_reset_confirm_action, (dialog, which) -> {
                    getRepository().resetStudyProgress();
                    getPreferenceManager().resetLearningAndChallengeProgress();
                    refreshStats();
                    UiUtils.showSnackbar(getBinding().getRoot(), getString(R.string.profile_reset_done));
                })
                .show();
    }

    private void refreshStats() {
        if (!isBindingAvailable()) {
            return;
        }
        getBinding().tvProfileName.setText(getPreferenceManager().getLearnerName());
        getBinding().tvDailyGoal.setText(
                getString(R.string.profile_daily_goal_label) + ": "
                        + getPreferenceManager().getDailyGoal() + " cards");

        int totalPoints = getRepository().getTotalPoints();
        getBinding().tvProfileChallengePoints.setText(
                getString(R.string.profile_stat_points) + ": " + totalPoints + " pts");

        UserProgress progress = getRepository().getUserProgress();

        int viewedPercent = progress.getViewedPercent();
        getBinding().tvProfileViewedRatio.setText(
                UiUtils.formatRatio(progress.getViewedCards(), progress.getTotalCards())
                        + " (" + UiUtils.formatPercent(viewedPercent) + ")");
        getBinding().progressProfileViewed.setProgress(viewedPercent);

        int masteryPercent = progress.getMasteryPercent();
        getBinding().tvProfileMastery.setText(
                UiUtils.formatRatio(progress.getMasteredCards(), progress.getTotalCards())
                        + " (" + UiUtils.formatPercent(masteryPercent) + ")");
        getBinding().progressProfileMastered.setProgress(masteryPercent);

        int totalGuides = getRepository().getLessons().size();
        int completedGuides = Math.min(totalGuides, getRepository().getCompletedLessonsCount());
        int guidesPercent = totalGuides > 0 ? Math.round((completedGuides * 100f) / totalGuides) : 0;
        getBinding().tvProfileGuidesRatio.setText(
                UiUtils.formatRatio(completedGuides, totalGuides)
                        + " (" + UiUtils.formatPercent(guidesPercent) + ")");
        getBinding().progressProfileGuides.setProgress(guidesPercent);

        getBinding().tvProfileQuizzes.setText(String.valueOf(progress.getQuizzesCompleted()));
        getBinding().tvProfileCorrectAnswers.setText(String.valueOf(progress.getCorrectAnswers()));
        getBinding().tvProfileIncorrectAnswers.setText(String.valueOf(progress.getIncorrectAnswers()));

        int accuracyPercent = progress.getQuizAccuracyPercent();
        getBinding().tvProfileAccuracy.setText(UiUtils.formatPercent(accuracyPercent));
        getBinding().progressProfileAccuracy.setProgress(accuracyPercent);

        getBinding().tvProfileSavedCount.setText(
                progress.getBookmarkedCards() + " saved cards • Tap to review");

        getBinding().tvProfileLearningHistory.setText(
                "Streak: " + progress.getStreakDays() + " day(s)"
                        + " • Categories explored: " + getRepository().getExploredCategoriesCount() + " / 10"
                        + " • Daily challenges: " + getRepository().getChallengesCompletedCount());

        List<QuizResult> recentQuizzes = getRepository().getRecentQuizResults(QUIZ_HISTORY_LIMIT);
        quizHistoryAdapter.submitList(recentQuizzes);
        getBinding().tvProfileQuizzesEmpty.setVisibility(
                recentQuizzes.isEmpty() ? View.VISIBLE : View.GONE);

        List<Achievement> achievements = AchievementManager.evaluateAndSync(
                progress, getRepository());
        int unlockedCount = 0;
        for (Achievement badge : achievements) {
            if (badge.isUnlocked()) {
                unlockedCount++;
            }
        }
        getBinding().tvProfileAchievementsCount.setText(
                unlockedCount + " / " + achievements.size() + " Unlocked");
        achievementAdapter.submitList(achievements);
    }
}
