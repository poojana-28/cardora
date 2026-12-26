package com.culturalflashcards.app.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.databinding.ItemQuizOptionBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * Reusable RecyclerView adapter for multiple-choice quiz options with answer feedback styling.
 */
public class QuizOptionAdapter extends RecyclerView.Adapter<QuizOptionAdapter.OptionViewHolder> {

    public interface OnOptionSelectedListener {
        void onOptionSelected(int position);
    }

    private final List<String> options = new ArrayList<>();
    private final OnOptionSelectedListener listener;
    private int selectedIndex = -1;
    private int correctIndex = -1;
    private boolean answered;

    public QuizOptionAdapter(OnOptionSelectedListener listener) {
        this.listener = listener;
    }

    public void submitOptions(List<String> newOptions) {
        options.clear();
        if (newOptions != null) {
            options.addAll(newOptions);
        }
        selectedIndex = -1;
        correctIndex = -1;
        answered = false;
        notifyDataSetChanged();
    }

    public void revealAnswer(int selectedIndex, int correctIndex) {
        if (answered) {
            return;
        }
        this.selectedIndex = selectedIndex;
        this.correctIndex = correctIndex;
        this.answered = true;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OptionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemQuizOptionBinding binding = ItemQuizOptionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new OptionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OptionViewHolder holder, int position) {
        holder.bind(options.get(position), position, answered, selectedIndex, correctIndex, listener);
    }

    @Override
    public int getItemCount() {
        return options.size();
    }

    static class OptionViewHolder extends RecyclerView.ViewHolder {

        private final ItemQuizOptionBinding binding;

        OptionViewHolder(ItemQuizOptionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(String text, int position, boolean answered, int selectedIndex,
                  int correctIndex, OnOptionSelectedListener listener) {
            Context context = binding.getRoot().getContext();
            char label = (char) ('A' + position);
            binding.tvOptionLabel.setText(String.valueOf(label));
            binding.tvOptionText.setText(text);

            int strokeColor = ContextCompat.getColor(context, R.color.md_theme_outlineVariant);
            int bgColor = ContextCompat.getColor(context, R.color.md_theme_surfaceContainerLow);
            int badgeBgColor = ContextCompat.getColor(context, R.color.md_theme_primaryContainer);
            int badgeTextColor = ContextCompat.getColor(context, R.color.md_theme_onPrimaryContainer);
            float cardAlpha = 1.0f;

            if (answered) {
                if (position == correctIndex) {
                    strokeColor = ContextCompat.getColor(context, R.color.status_success);
                    bgColor = ContextCompat.getColor(context, R.color.status_success_container);
                    badgeBgColor = ContextCompat.getColor(context, R.color.status_success);
                    badgeTextColor = ContextCompat.getColor(context, R.color.md_theme_onPrimary);
                } else if (position == selectedIndex) {
                    strokeColor = ContextCompat.getColor(context, R.color.status_error);
                    bgColor = ContextCompat.getColor(context, R.color.status_error_container);
                    badgeBgColor = ContextCompat.getColor(context, R.color.status_error);
                    badgeTextColor = ContextCompat.getColor(context, R.color.md_theme_onPrimary);
                } else {
                    cardAlpha = 0.65f;
                }
            }

            binding.cardOption.setAlpha(cardAlpha);
            binding.cardOption.setStrokeColor(strokeColor);
            binding.cardOption.setCardBackgroundColor(bgColor);
            ViewCompat.setBackgroundTintList(binding.tvOptionLabel, ColorStateList.valueOf(badgeBgColor));
            binding.tvOptionLabel.setTextColor(badgeTextColor);
            binding.cardOption.setClickable(!answered);
            binding.cardOption.setEnabled(!answered);
            binding.cardOption.setOnClickListener(v -> {
                if (!answered && listener != null) {
                    listener.onOptionSelected(position);
                }
            });
        }
    }
}
