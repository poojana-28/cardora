package com.culturalflashcards.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.databinding.ItemFlashcardBinding;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.utilities.CategoryIconMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * Reusable RecyclerView adapter displaying cultural flashcards with flip, mastery,
 * and bookmark actions.
 */
public class FlashcardAdapter extends RecyclerView.Adapter<FlashcardAdapter.FlashcardViewHolder> {

    public interface OnFlashcardActionListener {
        void onToggleMastered(Flashcard flashcard);
        void onToggleBookmark(Flashcard flashcard);
    }

    private final List<Flashcard> items = new ArrayList<>();
    private final OnFlashcardActionListener listener;
    private boolean showPronunciation = true;

    public FlashcardAdapter(OnFlashcardActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Flashcard> flashcards) {
        items.clear();
        if (flashcards != null) {
            items.addAll(flashcards);
        }
        notifyDataSetChanged();
    }

    public void setShowPronunciation(boolean showPronunciation) {
        if (this.showPronunciation != showPronunciation) {
            this.showPronunciation = showPronunciation;
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public FlashcardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFlashcardBinding binding = ItemFlashcardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new FlashcardViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FlashcardViewHolder holder, int position) {
        holder.bind(items.get(position), showPronunciation, listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class FlashcardViewHolder extends RecyclerView.ViewHolder {

        private final ItemFlashcardBinding binding;
        private boolean expanded;

        FlashcardViewHolder(ItemFlashcardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Flashcard card, boolean showPronunciation, OnFlashcardActionListener listener) {
            expanded = false;
            binding.ivCardIllustration.setImageResource(
                    CategoryIconMapper.resolveIcon(card.getIllustrationKey()));
            binding.tvTerm.setText(card.getTerm());
            binding.tvOriginBadge.setText(card.getOrigin() + " • " + card.getDifficultyLabel());
            binding.tvPronunciation.setText(card.getPronunciation());
            binding.tvPronunciation.setVisibility(
                    showPronunciation && card.getPronunciation() != null && !card.getPronunciation().isEmpty()
                            ? View.VISIBLE : View.GONE);

            binding.tvMeaning.setText(card.getMeaning());
            binding.tvCulturalNote.setText(card.getCulturalNote());
            binding.layoutBackContent.setVisibility(View.GONE);
            binding.tvTapHint.setText(R.string.flashcard_tap_to_reveal);

            binding.btnMastered.setText(card.isMastered()
                    ? R.string.flashcard_mastered : R.string.flashcard_mark_mastered);
            binding.btnBookmark.setText(card.isBookmarked()
                    ? R.string.flashcard_saved : R.string.flashcard_save);

            binding.cardContainer.setOnClickListener(v -> {
                expanded = !expanded;
                binding.layoutBackContent.setVisibility(expanded ? View.VISIBLE : View.GONE);
                binding.tvTapHint.setText(expanded
                        ? R.string.flashcard_tap_to_hide : R.string.flashcard_tap_to_reveal);
            });

            binding.btnMastered.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onToggleMastered(card);
                }
            });

            binding.btnBookmark.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onToggleBookmark(card);
                }
            });
        }
    }
}
