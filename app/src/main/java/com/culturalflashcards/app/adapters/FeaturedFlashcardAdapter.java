package com.culturalflashcards.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.databinding.ItemFeaturedFlashcardBinding;
import com.culturalflashcards.app.models.Flashcard;

import java.util.ArrayList;
import java.util.List;

/**
 * Horizontal carousel adapter for featured cultural flashcards on the Home screen.
 */
public class FeaturedFlashcardAdapter
        extends RecyclerView.Adapter<FeaturedFlashcardAdapter.FeaturedViewHolder> {

    public interface OnFeaturedCardClickListener {
        void onFeaturedCardClick(Flashcard flashcard);
    }

    private final List<Flashcard> items = new ArrayList<>();
    private final OnFeaturedCardClickListener listener;

    public FeaturedFlashcardAdapter(OnFeaturedCardClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Flashcard> flashcards) {
        items.clear();
        if (flashcards != null) {
            items.addAll(flashcards);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FeaturedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFeaturedFlashcardBinding binding = ItemFeaturedFlashcardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new FeaturedViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FeaturedViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class FeaturedViewHolder extends RecyclerView.ViewHolder {

        private final ItemFeaturedFlashcardBinding binding;

        FeaturedViewHolder(ItemFeaturedFlashcardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Flashcard card, OnFeaturedCardClickListener listener) {
            binding.tvFeaturedOrigin.setText(card.getOrigin());
            binding.tvFeaturedTerm.setText(card.getTerm());
            binding.tvFeaturedMeaning.setText(card.getMeaning());

            boolean hasPronunciation = card.getPronunciation() != null
                    && !card.getPronunciation().isEmpty();
            binding.tvFeaturedPronunciation.setText(card.getPronunciation());
            binding.tvFeaturedPronunciation.setVisibility(hasPronunciation ? View.VISIBLE : View.GONE);

            binding.tvFeaturedStatus.setText(card.isMastered()
                    ? R.string.flashcard_mastered : R.string.home_featured_tap_to_study);

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFeaturedCardClick(card);
                }
            });
        }
    }
}
