package com.culturalflashcards.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.activities.CategoryDetailActivity;
import com.culturalflashcards.app.activities.DailyChallengeActivity;
import com.culturalflashcards.app.adapters.CategoryAdapter;
import com.culturalflashcards.app.adapters.FeaturedFlashcardAdapter;
import com.culturalflashcards.app.databinding.FragmentHomeBinding;
import com.culturalflashcards.app.models.CultureCategory;
import com.culturalflashcards.app.models.DailyFact;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.models.UserProgress;
import com.culturalflashcards.app.utilities.Constants;
import com.culturalflashcards.app.utilities.DailyChallengeManager;
import com.culturalflashcards.app.utilities.NavigationHost;
import com.culturalflashcards.app.utilities.UiUtils;

import java.util.List;

/**
 * Rich Home dashboard featuring brand header with profile shortcut, learning progress
 * overview, daily cultural fact, continue learning prompt, quiz shortcut, featured
 * flashcards carousel, and cultural deck exploration.
 */
public class HomeFragment extends BaseFragment<FragmentHomeBinding> {

    private static final int FEATURED_LIMIT = 5;

    private CategoryAdapter categoryAdapter;
    private FeaturedFlashcardAdapter featuredAdapter;
    private long nextDeckCategoryId = Constants.INVALID_ID;

    @NonNull
    @Override
    protected FragmentHomeBinding inflateBinding(@NonNull LayoutInflater inflater,
                                                 @Nullable ViewGroup container) {
        return FragmentHomeBinding.inflate(inflater, container, false);
    }

    @Override
    protected void setupViews(@NonNull View view, @Nullable Bundle savedInstanceState) {
        featuredAdapter = new FeaturedFlashcardAdapter(flashcard -> {
            if (getActivity() instanceof NavigationHost) {
                ((NavigationHost) getActivity()).openFlashcardsForCategory(flashcard.getCategoryId());
            }
        });
        getBinding().rvFeaturedFlashcards.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        getBinding().rvFeaturedFlashcards.setAdapter(featuredAdapter);

        categoryAdapter = new CategoryAdapter(category ->
                startActivity(CategoryDetailActivity.createIntent(requireContext(), category.getId())));
        getBinding().rvCategories.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        getBinding().rvCategories.setAdapter(categoryAdapter);

        getBinding().btnProfileShortcut.setOnClickListener(v -> navigateTo(Constants.NAV_PROFILE));
        getBinding().btnOpenFlashcards.setOnClickListener(v -> navigateTo(Constants.NAV_FLASHCARDS));
        getBinding().btnOpenQuiz.setOnClickListener(v -> navigateTo(Constants.NAV_QUIZ));
        getBinding().cardQuizShortcut.setOnClickListener(v -> navigateTo(Constants.NAV_QUIZ));
        getBinding().cardDailyChallenge.setOnClickListener(v ->
                startActivity(new android.content.Intent(requireContext(), DailyChallengeActivity.class)));
        getBinding().btnSeeAllFeatured.setOnClickListener(v -> navigateTo(Constants.NAV_FLASHCARDS));

        View.OnClickListener continueListener = v -> {
            if (getActivity() instanceof NavigationHost) {
                NavigationHost host = (NavigationHost) getActivity();
                if (nextDeckCategoryId != Constants.INVALID_ID) {
                    host.openFlashcardsForCategory(nextDeckCategoryId);
                } else {
                    host.navigateToSection(Constants.NAV_FLASHCARDS);
                }
            }
        };
        getBinding().btnContinueLearning.setOnClickListener(continueListener);
        getBinding().cardContinueLearning.setOnClickListener(continueListener);

        refreshContent();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isVisible()) {
            refreshContent();
        }
    }

    @Override
    public void onTabSelected() {
        refreshContent();
    }

    @Override
    public void onTabReselected() {
        if (isBindingAvailable()) {
            getBinding().getRoot().smoothScrollTo(0, 0);
        }
    }

    private void navigateTo(String navTag) {
        if (getActivity() instanceof NavigationHost) {
            ((NavigationHost) getActivity()).navigateToSection(navTag);
        }
    }

    private void refreshContent() {
        if (!isBindingAvailable()) {
            return;
        }

        String learnerName = getPreferenceManager().getLearnerName();
        getBinding().tvGreeting.setText("Welcome back, " + learnerName);

        // Progress overview
        UserProgress progress = getRepository().getUserProgress();
        int masteryPercent = progress.getMasteryPercent();
        getBinding().tvMasteryPercent.setText(UiUtils.formatPercent(masteryPercent));
        getBinding().progressOverallMastery.setProgress(masteryPercent);
        getBinding().tvStatMastered.setText(
                UiUtils.formatRatio(progress.getMasteredCards(), progress.getTotalCards()));
        getBinding().tvStatStreak.setText(String.valueOf(progress.getStreakDays()));
        getBinding().tvStatSaved.setText(String.valueOf(progress.getBookmarkedCards()));

        // Daily cultural fact
        DailyFact dailyFact = getRepository().getDailyFact();
        getBinding().tvFactRegion.setText(dailyFact.getRegion());
        getBinding().tvFactTitle.setText(dailyFact.getTitle());
        getBinding().tvFactBody.setText(dailyFact.getFact());

        // Daily challenge status
        boolean challengeDone = DailyChallengeManager.getTodayDateKey()
                .equals(getPreferenceManager().getLastChallengeDate());
        String statusLabel = getString(challengeDone
                ? R.string.daily_challenge_status_done : R.string.daily_challenge_status_available);
        getBinding().tvHomeChallengeStatus.setText(
                statusLabel.toUpperCase() + " • " + getPreferenceManager().getTotalPoints() + " PTS");

        // Continue learning card
        Flashcard nextCard = getRepository().getNextUnmasteredFlashcard();
        if (nextCard != null) {
            nextDeckCategoryId = nextCard.getCategoryId();
            getBinding().tvContinueMeta.setText(
                    nextCard.getOrigin().toUpperCase() + " • " + nextCard.getDifficultyLabel().toUpperCase());
            getBinding().tvContinueTerm.setText(nextCard.getTerm());
            getBinding().tvContinueSubtitle.setText(nextCard.getPronunciation() != null
                    && !nextCard.getPronunciation().isEmpty()
                    ? nextCard.getPronunciation() : nextCard.getMeaning());
            getBinding().btnContinueLearning.setText(R.string.home_continue_cta);
        } else {
            nextDeckCategoryId = Constants.INVALID_ID;
            getBinding().tvContinueMeta.setText(R.string.home_hero_badge);
            getBinding().tvContinueTerm.setText(R.string.home_continue_complete_title);
            getBinding().tvContinueSubtitle.setText(R.string.home_continue_complete_body);
            getBinding().btnContinueLearning.setText(R.string.home_cta_study);
        }

        // Featured flashcards carousel
        featuredAdapter.submitList(getRepository().getFeaturedFlashcards(FEATURED_LIMIT));

        // Explore cultures decks
        List<CultureCategory> categories = getRepository().getCategories();
        categoryAdapter.submitList(categories);
    }
}
