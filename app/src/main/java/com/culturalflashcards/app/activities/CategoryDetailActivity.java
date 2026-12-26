package com.culturalflashcards.app.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.culturalflashcards.app.database.CulturalRepository;
import com.culturalflashcards.app.databinding.ActivityCategoryDetailBinding;
import com.culturalflashcards.app.models.CultureCategory;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.utilities.CategoryIconMapper;
import com.culturalflashcards.app.utilities.Constants;
import com.culturalflashcards.app.utilities.FlashcardDeckController;
import com.culturalflashcards.app.utilities.PreferenceManager;
import com.culturalflashcards.app.utilities.UiUtils;

import java.util.List;

/**
 * Dedicated content page for a selected cultural category, displaying its banner,
 * mastery progress, and interactive 3D flip-card deck.
 */
public class CategoryDetailActivity extends AppCompatActivity {

    private ActivityCategoryDetailBinding binding;
    private CulturalRepository repository;
    private PreferenceManager preferenceManager;
    private FlashcardDeckController deckController;
    private long categoryId = Constants.INVALID_ID;

    public static Intent createIntent(Context context, long categoryId) {
        Intent intent = new Intent(context, CategoryDetailActivity.class);
        intent.putExtra(Constants.ARG_CATEGORY_ID, categoryId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityCategoryDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.categoryDetailRoot, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        repository = CulturalRepository.getInstance(this);
        preferenceManager = new PreferenceManager(this);
        categoryId = getIntent().getLongExtra(Constants.ARG_CATEGORY_ID, Constants.INVALID_ID);

        if (categoryId == Constants.INVALID_ID) {
            finish();
            return;
        }
        preferenceManager.markCategoryExplored(categoryId);

        binding.toolbarCategory.setNavigationOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed());

        deckController = new FlashcardDeckController(binding.includeDeck,
                new FlashcardDeckController.OnDeckActionListener() {
                    @Override
                    public void onToggleBookmark(Flashcard flashcard) {
                        boolean updated = !flashcard.isBookmarked();
                        repository.toggleBookmarked(flashcard.getId(), updated);
                        UiUtils.showSnackbar(binding.getRoot(),
                                updated ? "Bookmarked flashcard" : "Removed from bookmarks");
                        bindCategoryData(true);
                    }

                    @Override
                    public void onToggleMastered(Flashcard flashcard) {
                        boolean updated = !flashcard.isMastered();
                        repository.toggleMastered(flashcard.getId(), updated);
                        UiUtils.showSnackbar(binding.getRoot(),
                                updated ? "Marked as mastered" : "Moved back to learning");
                        bindCategoryData(true);
                    }

                    @Override
                    public void onCardViewed(Flashcard flashcard) {
                        repository.markFlashcardViewed(flashcard.getId());
                    }
                });

        deckController.setShowPronunciation(preferenceManager.isShowPronunciationEnabled());
        bindCategoryData(false);
    }

    private void bindCategoryData(boolean preserveIndex) {
        CultureCategory category = repository.getCategoryById(categoryId);
        if (category == null) {
            finish();
            return;
        }

        binding.toolbarCategory.setTitle(category.getName());
        binding.ivDetailIcon.setImageResource(CategoryIconMapper.resolveIcon(category.getIconKey()));
        binding.tvDetailRegion.setText(category.getRegion().toUpperCase());
        binding.tvDetailTitle.setText(category.getName());
        binding.tvDetailDescription.setText(category.getDescription());

        int percent = category.getProgressPercent();
        binding.progressDetailMastery.setProgress(percent);
        binding.tvDetailProgress.setText(
                UiUtils.formatRatio(category.getMasteredCount(), category.getCardCount())
                        + " mastered (" + UiUtils.formatPercent(percent) + ")");

        List<Flashcard> cards = repository.getFlashcardsByCategory(categoryId);
        deckController.submitCards(cards, preserveIndex);
        binding.tvDetailEmpty.setVisibility(cards.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
