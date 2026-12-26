package com.culturalflashcards.app.fragments;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.activities.AddFlashcardActivity;
import com.culturalflashcards.app.databinding.FragmentFlashcardsBinding;
import com.culturalflashcards.app.models.CultureCategory;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.utilities.Constants;
import com.culturalflashcards.app.utilities.FlashcardDeckController;
import com.culturalflashcards.app.utilities.UiUtils;
import com.google.android.material.chip.Chip;

import java.util.List;

/**
 * Interactive Flashcards section allowing category-wise exploration with
 * 3D flip cards, Previous/Next navigation, card counter, and bookmarking.
 */
public class FlashcardsFragment extends BaseFragment<FragmentFlashcardsBinding> {

    private static final long FILTER_ALL = Constants.INVALID_ID;
    private static final long FILTER_SAVED = -2L;

    private FlashcardDeckController deckController;
    private long activeFilterId = FILTER_ALL;
    private int activeDifficultyFilter;
    private String searchQuery = "";
    private boolean lastPronunciationEnabled = true;
    private int lastDataVersion;

    private final ActivityResultLauncher<Intent> addCardLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    lastDataVersion = getRepository().getDataVersion();
                    loadFlashcards(false);
                }
            });

    @NonNull
    @Override
    protected FragmentFlashcardsBinding inflateBinding(@NonNull LayoutInflater inflater,
                                                       @Nullable ViewGroup container) {
        return FragmentFlashcardsBinding.inflate(inflater, container, false);
    }

    @Override
    protected void setupViews(@NonNull View view, @Nullable Bundle savedInstanceState) {
        deckController = new FlashcardDeckController(getBinding().includeDeck,
                new FlashcardDeckController.OnDeckActionListener() {
                    @Override
                    public void onToggleBookmark(Flashcard flashcard) {
                        boolean updatedState = !flashcard.isBookmarked();
                        getRepository().toggleBookmarked(flashcard.getId(), updatedState);
                        lastDataVersion = getRepository().getDataVersion();
                        UiUtils.showSnackbar(getBinding().getRoot(),
                                updatedState ? "Bookmarked flashcard" : "Removed from bookmarks");
                        loadFlashcards(true);
                    }

                    @Override
                    public void onToggleMastered(Flashcard flashcard) {
                        boolean updatedState = !flashcard.isMastered();
                        getRepository().toggleMastered(flashcard.getId(), updatedState);
                        lastDataVersion = getRepository().getDataVersion();
                        UiUtils.showSnackbar(getBinding().getRoot(),
                                updatedState ? "Marked as mastered" : "Moved back to learning");
                        loadFlashcards(true);
                    }

                    @Override
                    public void onCardViewed(Flashcard flashcard) {
                        getRepository().markFlashcardViewed(flashcard.getId());
                        getRepository().markCategoryExplored(flashcard.getCategoryId());
                        lastDataVersion = getRepository().getDataVersion();
                    }
                });

        lastPronunciationEnabled = getPreferenceManager().isShowPronunciationEnabled();
        deckController.setShowPronunciation(lastPronunciationEnabled);
        lastDataVersion = getRepository().getDataVersion();

        buildFilterChips();
        buildDifficultyChips();
        setupSearchInput();
        getBinding().fabAddFlashcard.setOnClickListener(v ->
                addCardLauncher.launch(new Intent(requireContext(), AddFlashcardActivity.class)));
        loadFlashcards(false);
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
        if (!isBindingAvailable()) {
            return;
        }
        boolean currentPronunciation = getPreferenceManager().isShowPronunciationEnabled();
        if (currentPronunciation != lastPronunciationEnabled) {
            lastPronunciationEnabled = currentPronunciation;
            deckController.setShowPronunciation(currentPronunciation);
        }

        int currentDataVersion = getRepository().getDataVersion();
        if (currentDataVersion != lastDataVersion) {
            lastDataVersion = currentDataVersion;
            loadFlashcards(true);
        }
    }

    @Override
    public void onTabReselected() {
        if (isBindingAvailable()) {
            getBinding().scrollFlashcards.smoothScrollTo(0, 0);
        }
    }

    public void applyCategoryFilter(long categoryId) {
        activeFilterId = categoryId;
        if (!isBindingAvailable()) {
            return;
        }
        syncChipSelection();
        loadFlashcards(false);
    }

    public void applySavedFilter() {
        applyCategoryFilter(FILTER_SAVED);
    }

    private void buildFilterChips() {
        getBinding().chipGroupFilters.removeAllViews();

        addChip(FILTER_ALL, getString(R.string.flashcard_filter_all));
        addChip(FILTER_SAVED, getString(R.string.flashcard_filter_saved));

        List<CultureCategory> categories = getRepository().getCategories();
        for (CultureCategory category : categories) {
            addChip(category.getId(), category.getName());
        }

        syncChipSelection();
    }

    private void addChip(long filterId, String label) {
        Chip chip = new Chip(requireContext());
        chip.setText(label);
        chip.setTag(filterId);
        chip.setCheckable(true);
        chip.setCheckedIconVisible(false);
        chip.setChipBackgroundColorResource(R.color.chip_bg_selector);
        chip.setTextColor(ContextCompat.getColorStateList(requireContext(), R.color.chip_text_selector));
        chip.setChipStrokeColorResource(R.color.chip_stroke_selector);
        chip.setChipStrokeWidthResource(R.dimen.stroke_hairline);
        chip.setOnClickListener(v -> {
            activeFilterId = filterId;
            loadFlashcards(false);
        });
        getBinding().chipGroupFilters.addView(chip);
    }

    private void setupSearchInput() {
        getBinding().etSearchFlashcards.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString();
                loadFlashcards(false);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void buildDifficultyChips() {
        getBinding().chipGroupDifficulty.removeAllViews();
        addDifficultyChip(0, getString(R.string.flashcard_difficulty_all));
        addDifficultyChip(Flashcard.DIFFICULTY_EASY, getString(R.string.flashcard_difficulty_easy));
        addDifficultyChip(Flashcard.DIFFICULTY_MEDIUM, getString(R.string.flashcard_difficulty_medium));
        addDifficultyChip(Flashcard.DIFFICULTY_HARD, getString(R.string.flashcard_difficulty_hard));
    }

    private void addDifficultyChip(int difficultyLevel, String label) {
        Chip chip = new Chip(requireContext());
        chip.setText(label);
        chip.setTag(difficultyLevel);
        chip.setCheckable(true);
        chip.setChecked(difficultyLevel == activeDifficultyFilter);
        chip.setCheckedIconVisible(false);
        chip.setChipBackgroundColorResource(R.color.chip_bg_selector);
        chip.setTextColor(ContextCompat.getColorStateList(requireContext(), R.color.chip_text_selector));
        chip.setChipStrokeColorResource(R.color.chip_stroke_selector);
        chip.setChipStrokeWidthResource(R.dimen.stroke_hairline);
        chip.setOnClickListener(v -> {
            activeDifficultyFilter = difficultyLevel;
            loadFlashcards(false);
        });
        getBinding().chipGroupDifficulty.addView(chip);
    }

    private void syncChipSelection() {
        for (int i = 0; i < getBinding().chipGroupFilters.getChildCount(); i++) {
            View child = getBinding().chipGroupFilters.getChildAt(i);
            if (child instanceof Chip && child.getTag() instanceof Long) {
                ((Chip) child).setChecked(((Long) child.getTag()) == activeFilterId);
            }
        }
    }

    private void loadFlashcards(boolean preserveIndex) {
        if (!isBindingAvailable()) {
            return;
        }
        deckController.setShowPronunciation(getPreferenceManager().isShowPronunciationEnabled());

        boolean savedOnly = activeFilterId == FILTER_SAVED;
        long categoryId = savedOnly || activeFilterId == FILTER_ALL ? 0L : activeFilterId;
        List<Flashcard> cards = getRepository().filterFlashcards(
                categoryId, savedOnly, activeDifficultyFilter, searchQuery);

        deckController.submitCards(cards, preserveIndex);
        getBinding().cardEmptyFlashcards.setVisibility(cards.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
