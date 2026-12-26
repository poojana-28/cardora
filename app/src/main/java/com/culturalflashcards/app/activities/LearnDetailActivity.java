package com.culturalflashcards.app.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.adapters.FlashcardAdapter;
import com.culturalflashcards.app.database.CulturalRepository;
import com.culturalflashcards.app.databinding.ActivityLearnDetailBinding;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.models.LearnLesson;
import com.culturalflashcards.app.utilities.CategoryIconMapper;
import com.culturalflashcards.app.utilities.Constants;
import com.culturalflashcards.app.utilities.PreferenceManager;
import com.culturalflashcards.app.utilities.UiUtils;
import com.google.android.material.chip.Chip;

import java.util.List;

/**
 * Detailed educational learning page displaying topic title, illustration,
 * introduction, important facts, cultural examples, interesting information,
 * related topics, related flashcards, and completion tracking.
 */
public class LearnDetailActivity extends AppCompatActivity {

    private ActivityLearnDetailBinding binding;
    private CulturalRepository repository;
    private PreferenceManager preferenceManager;
    private FlashcardAdapter relatedCardsAdapter;
    private LearnLesson currentLesson;

    public static Intent createIntent(Context context, long lessonId) {
        Intent intent = new Intent(context, LearnDetailActivity.class);
        intent.putExtra(Constants.ARG_LESSON_ID, lessonId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityLearnDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.learnDetailRoot, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbarLearnDetail.setNavigationOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed());

        repository = CulturalRepository.getInstance(this);
        preferenceManager = new PreferenceManager(this);

        long lessonId = getIntent().getLongExtra(Constants.ARG_LESSON_ID, Constants.INVALID_ID);
        currentLesson = findLesson(lessonId);
        if (currentLesson == null) {
            finish();
            return;
        }

        bindLesson(currentLesson);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentLesson != null) {
            if (relatedCardsAdapter != null) {
                relatedCardsAdapter.setShowPronunciation(
                        preferenceManager.isShowPronunciationEnabled());
                refreshRelatedFlashcards(currentLesson);
            }
            updateCompletionUi();
        }
    }

    private LearnLesson findLesson(long lessonId) {
        for (LearnLesson item : repository.getLessons()) {
            if (item.getId() == lessonId) {
                return item;
            }
        }
        return null;
    }

    private void bindLesson(LearnLesson lesson) {
        binding.toolbarLearnDetail.setTitle(lesson.getTopicCategory());
        binding.ivLearnDetailIcon.setImageResource(
                CategoryIconMapper.resolveIcon(lesson.getIconKey()));
        binding.tvLearnDetailCategory.setText(lesson.getTopicCategory().toUpperCase());
        binding.tvLearnDetailMeta.setText(
                lesson.getRegion() + " • " + lesson.getLevel()
                        + " • " + lesson.getEstimatedMinutes() + " min read");
        binding.tvLearnDetailTitle.setText(lesson.getTitle());
        binding.tvLearnDetailOverview.setText(lesson.getOverview());

        binding.tvLearnDetailPoints.setText(formatNumberedList(lesson.getKeyPoints()));
        binding.tvLearnDetailExamples.setText(formatBulletedList(lesson.getCulturalExamples()));
        binding.tvLearnDetailInteresting.setText(lesson.getInterestingInfo());
        binding.tvLearnDetailTakeaway.setText(lesson.getTakeaway());

        bindRelatedTopics(lesson);
        bindRelatedFlashcards(lesson);
        updateCompletionUi();

        binding.btnLearnMarkCompleted.setOnClickListener(v -> {
            boolean newState = !repository.isLessonCompleted(lesson.getId());
            repository.setLessonCompleted(lesson.getId(), newState);
            updateCompletionUi();
            UiUtils.showSnackbar(binding.getRoot(), getString(newState
                    ? R.string.learn_marked_completed_msg : R.string.learn_marked_incomplete_msg));
        });

        binding.btnLearnPracticeCards.setOnClickListener(v ->
                startActivity(CategoryDetailActivity.createIntent(this, lesson.getCategoryId())));
    }

    private void bindRelatedTopics(LearnLesson lesson) {
        binding.chipGroupRelatedTopics.removeAllViews();
        List<Long> relatedIds = lesson.getRelatedLessonIds();
        if (relatedIds.isEmpty()) {
            binding.tvRelatedTopicsHeader.setVisibility(View.GONE);
            return;
        }
        binding.tvRelatedTopicsHeader.setVisibility(View.VISIBLE);
        for (Long relatedId : relatedIds) {
            LearnLesson related = findLesson(relatedId);
            if (related != null) {
                Chip chip = new Chip(this);
                chip.setText(related.getTopicCategory() + ": " + related.getTitle());
                chip.setChipBackgroundColorResource(R.color.md_theme_primaryContainer);
                chip.setTextColor(ContextCompat.getColor(this, R.color.md_theme_onPrimaryContainer));
                chip.setChipStrokeWidth(0f);
                chip.setOnClickListener(v -> startActivity(createIntent(this, related.getId())));
                binding.chipGroupRelatedTopics.addView(chip);
            }
        }
    }

    private void bindRelatedFlashcards(LearnLesson lesson) {
        relatedCardsAdapter = new FlashcardAdapter(new FlashcardAdapter.OnFlashcardActionListener() {
            @Override
            public void onToggleMastered(Flashcard flashcard) {
                boolean updated = !flashcard.isMastered();
                repository.toggleMastered(flashcard.getId(), updated);
                refreshRelatedFlashcards(lesson);
            }

            @Override
            public void onToggleBookmark(Flashcard flashcard) {
                boolean updated = !flashcard.isBookmarked();
                repository.toggleBookmarked(flashcard.getId(), updated);
                refreshRelatedFlashcards(lesson);
            }
        });
        relatedCardsAdapter.setShowPronunciation(preferenceManager.isShowPronunciationEnabled());
        binding.rvLearnRelatedFlashcards.setLayoutManager(new LinearLayoutManager(this));
        binding.rvLearnRelatedFlashcards.setAdapter(relatedCardsAdapter);
        refreshRelatedFlashcards(lesson);
    }

    private void refreshRelatedFlashcards(LearnLesson lesson) {
        List<Flashcard> cards = repository.getFlashcardsByCategory(lesson.getCategoryId());
        if (cards.isEmpty()) {
            binding.tvRelatedCardsHeader.setVisibility(View.GONE);
            binding.rvLearnRelatedFlashcards.setVisibility(View.GONE);
            return;
        }
        List<Flashcard> preview = cards.size() > 2 ? cards.subList(0, 2) : cards;
        relatedCardsAdapter.submitList(preview);
    }

    private void updateCompletionUi() {
        boolean completed = repository.isLessonCompleted(currentLesson.getId());
        binding.tvLearnDetailCompletedPill.setVisibility(completed ? View.VISIBLE : View.GONE);
        binding.btnLearnMarkCompleted.setText(
                completed ? R.string.learn_completed_badge : R.string.learn_mark_completed);
    }

    private String formatNumberedList(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                sb.append("\n\n");
            }
            sb.append(i + 1).append(". ").append(items.get(i));
        }
        return sb.toString();
    }

    private String formatBulletedList(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                sb.append("\n\n");
            }
            sb.append("• ").append(items.get(i));
        }
        return sb.toString();
    }
}
