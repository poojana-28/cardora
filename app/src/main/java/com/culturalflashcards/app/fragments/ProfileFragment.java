package com.culturalflashcards.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.databinding.FragmentProfileBinding;
import com.culturalflashcards.app.models.UserProgress;
import com.culturalflashcards.app.utilities.NavigationHost;
import com.culturalflashcards.app.utilities.UiUtils;

/**
 * Profile section displaying study statistics and learner preferences.
 */
public class ProfileFragment extends BaseFragment<FragmentProfileBinding> {

    @NonNull
    @Override
    protected FragmentProfileBinding inflateBinding(@NonNull LayoutInflater inflater,
                                                    @Nullable ViewGroup container) {
        return FragmentProfileBinding.inflate(inflater, container, false);
    }

    @Override
    protected void setupViews(@NonNull View view, @Nullable Bundle savedInstanceState) {
        getBinding().switchPronunciation.setChecked(
                getPreferenceManager().isShowPronunciationEnabled());
        getBinding().switchPronunciation.setOnCheckedChangeListener((buttonView, isChecked) ->
                getPreferenceManager().setShowPronunciationEnabled(isChecked));

        getBinding().cardProfileSaved.setOnClickListener(v -> {
            if (getActivity() instanceof NavigationHost) {
                ((NavigationHost) getActivity()).openSavedFlashcards();
            }
        });

        getBinding().btnResetProgress.setOnClickListener(v -> {
            getRepository().resetStudyProgress();
            refreshStats();
            UiUtils.showSnackbar(getBinding().getRoot(), getString(R.string.profile_reset_done));
        });

        refreshStats();
    }

    @Override
    public void onTabSelected() {
        refreshStats();
    }

    private void refreshStats() {
        if (!isBindingAvailable()) {
            return;
        }
        getBinding().tvProfileName.setText(getPreferenceManager().getLearnerName());
        getBinding().tvDailyGoal.setText(
                getString(R.string.profile_daily_goal_label) + ": "
                        + getPreferenceManager().getDailyGoal() + " cards");

        UserProgress progress = getRepository().getUserProgress();
        getBinding().tvProfileMastery.setText(UiUtils.formatPercent(progress.getMasteryPercent()));
        getBinding().tvProfileQuizzes.setText(String.valueOf(progress.getQuizzesCompleted()));
        getBinding().tvProfileAccuracy.setText(UiUtils.formatPercent(progress.getQuizAccuracyPercent()));
        getBinding().tvProfileSavedCount.setText(
                progress.getBookmarkedCards() + " saved cards • Tap to review");
    }
}
