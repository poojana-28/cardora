package com.culturalflashcards.app.utilities;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.NonNull;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.databinding.ViewFlashcardDeckBinding;
import com.culturalflashcards.app.models.Flashcard;

import java.util.ArrayList;
import java.util.List;

/**
 * Reusable controller managing an interactive 3D flip-card deck with
 * Previous/Next navigation, card counter, bookmarking, and mastery tracking.
 */
public class FlashcardDeckController {

    public interface OnDeckActionListener {
        void onToggleBookmark(Flashcard flashcard);
        void onToggleMastered(Flashcard flashcard);
        default void onCardViewed(Flashcard flashcard) {}
    }

    private static final long FLIP_HALF_DURATION_MS = 170L;

    private final ViewFlashcardDeckBinding binding;
    private final OnDeckActionListener listener;
    private final List<Flashcard> cards = new ArrayList<>();
    private int currentIndex;
    private boolean showingBack;
    private boolean isFlipping;
    private boolean showPronunciation = true;

    public FlashcardDeckController(@NonNull ViewFlashcardDeckBinding binding,
                                   @NonNull OnDeckActionListener listener) {
        this.binding = binding;
        this.listener = listener;
        setupCameraDistance();
        setupListeners();
    }

    private void setupCameraDistance() {
        float scale = binding.getRoot().getResources().getDisplayMetrics().density;
        float distance = 8000f * scale;
        binding.cardFront.setCameraDistance(distance);
        binding.cardBack.setCameraDistance(distance);
    }

    private void setupListeners() {
        binding.cardFlipStage.setOnClickListener(v -> flipCard());
        binding.btnDeckPrevious.setOnClickListener(v -> showPreviousCard());
        binding.btnDeckNext.setOnClickListener(v -> showNextCard());

        binding.btnDeckBookmark.setOnClickListener(v -> {
            Flashcard current = getCurrentCard();
            if (current != null) {
                listener.onToggleBookmark(current);
            }
        });

        binding.btnDeckMastered.setOnClickListener(v -> {
            Flashcard current = getCurrentCard();
            if (current != null) {
                listener.onToggleMastered(current);
            }
        });
    }

    public void setShowPronunciation(boolean showPronunciation) {
        if (this.showPronunciation != showPronunciation) {
            this.showPronunciation = showPronunciation;
            bindCurrentCard();
        }
    }

    public void submitCards(List<Flashcard> newCards, boolean preserveIndex) {
        cards.clear();
        if (newCards != null) {
            cards.addAll(newCards);
        }

        if (cards.isEmpty()) {
            currentIndex = 0;
            binding.deckRoot.setVisibility(View.GONE);
            return;
        }

        binding.deckRoot.setVisibility(View.VISIBLE);
        if (!preserveIndex || currentIndex >= cards.size()) {
            currentIndex = 0;
        }
        resetToFrontImmediate();
        bindCurrentCard();
    }

    public Flashcard getCurrentCard() {
        if (cards.isEmpty() || currentIndex < 0 || currentIndex >= cards.size()) {
            return null;
        }
        return cards.get(currentIndex);
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    private void showPreviousCard() {
        if (isFlipping || currentIndex <= 0) {
            return;
        }
        currentIndex--;
        transitionToCard(-1);
    }

    private void showNextCard() {
        if (isFlipping || currentIndex >= cards.size() - 1) {
            return;
        }
        currentIndex++;
        transitionToCard(1);
    }

    private void transitionToCard(int direction) {
        resetToFrontImmediate();
        bindCurrentCard();
        float offset = 28f * binding.getRoot().getResources().getDisplayMetrics().density * direction;
        binding.cardFlipStage.setTranslationX(offset);
        binding.cardFlipStage.setAlpha(0.35f);
        binding.cardFlipStage.animate()
                .translationX(0f)
                .alpha(1f)
                .setDuration(200L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void resetToFrontImmediate() {
        isFlipping = false;
        showingBack = false;
        binding.cardFront.animate().cancel();
        binding.cardBack.animate().cancel();
        binding.cardFront.setRotationY(0f);
        binding.cardBack.setRotationY(0f);
        binding.cardFront.setVisibility(View.VISIBLE);
        binding.cardBack.setVisibility(View.GONE);
    }

    private void flipCard() {
        if (isFlipping || cards.isEmpty()) {
            return;
        }
        isFlipping = true;

        final View outgoing = showingBack ? binding.cardBack : binding.cardFront;
        final View incoming = showingBack ? binding.cardFront : binding.cardBack;
        final float outTarget = showingBack ? 90f : -90f;
        final float inStart = showingBack ? -90f : 90f;

        outgoing.animate()
                .rotationY(outTarget)
                .setDuration(FLIP_HALF_DURATION_MS)
                .setInterpolator(new AccelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        outgoing.animate().setListener(null);
                        outgoing.setVisibility(View.GONE);
                        outgoing.setRotationY(0f);

                        incoming.setRotationY(inStart);
                        incoming.setVisibility(View.VISIBLE);
                        incoming.animate()
                                .rotationY(0f)
                                .setDuration(FLIP_HALF_DURATION_MS)
                                .setInterpolator(new DecelerateInterpolator())
                                .setListener(new AnimatorListenerAdapter() {
                                    @Override
                                    public void onAnimationEnd(Animator animation) {
                                        incoming.animate().setListener(null);
                                        showingBack = !showingBack;
                                        isFlipping = false;
                                    }
                                })
                                .start();
                    }
                })
                .start();
    }

    private void bindCurrentCard() {
        Flashcard card = getCurrentCard();
        if (card == null) {
            return;
        }
        listener.onCardViewed(card);

        int total = cards.size();
        int displayPosition = currentIndex + 1;

        binding.tvCardCounter.setText("Card " + displayPosition + " / " + total);
        binding.progressDeck.setMax(total);
        binding.progressDeck.setProgress(displayPosition);

        // Front side
        binding.ivFrontIllustration.setImageResource(
                CategoryIconMapper.resolveIcon(card.getIllustrationKey()));
        String categoryLabel = card.getCategoryName() != null && !card.getCategoryName().isEmpty()
                ? card.getCategoryName() : card.getOrigin();
        binding.tvFrontCategory.setText(categoryLabel);
        binding.tvFrontOrigin.setText(card.getOrigin());
        binding.tvFrontDifficulty.setText(card.getDifficultyLabel());
        binding.tvFrontQuestion.setText(card.getQuestion());

        boolean hasPronunciation = showPronunciation
                && card.getPronunciation() != null
                && !card.getPronunciation().isEmpty();
        binding.tvFrontPronunciation.setText(card.getPronunciation());
        binding.tvFrontPronunciation.setVisibility(hasPronunciation ? View.VISIBLE : View.GONE);

        // Back side
        binding.tvBackOrigin.setText(card.getOrigin());
        binding.tvBackAnswer.setText(card.getShortAnswer());
        binding.tvBackExplanation.setText(card.getDetailedExplanation());

        // Bookmark & Mastered buttons
        binding.btnDeckBookmark.setText(card.isBookmarked()
                ? R.string.flashcard_saved : R.string.flashcard_save);
        binding.btnDeckBookmark.setIconResource(card.isBookmarked()
                ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_outline);

        binding.btnDeckMastered.setText(card.isMastered()
                ? R.string.flashcard_mastered : R.string.flashcard_mark_mastered);

        // Previous / Next button states
        binding.btnDeckPrevious.setEnabled(currentIndex > 0);
        binding.btnDeckPrevious.setAlpha(currentIndex > 0 ? 1f : 0.45f);
        binding.btnDeckNext.setEnabled(currentIndex < total - 1);
        binding.btnDeckNext.setAlpha(currentIndex < total - 1 ? 1f : 0.45f);
    }
}
