package com.culturalflashcards.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.culturalflashcards.app.databinding.ItemQuizHistoryBinding;
import com.culturalflashcards.app.models.QuizResult;
import com.culturalflashcards.app.utilities.UiUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Displays completed quiz attempts in the Profile screen's Completed Quizzes section.
 */
public class QuizHistoryAdapter extends RecyclerView.Adapter<QuizHistoryAdapter.HistoryViewHolder> {

    private final List<QuizResult> items = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d", Locale.US);

    public void submitList(List<QuizResult> results) {
        items.clear();
        if (results != null) {
            items.addAll(results);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemQuizHistoryBinding binding = ItemQuizHistoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new HistoryViewHolder(binding, dateFormat);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {

        private final ItemQuizHistoryBinding binding;
        private final SimpleDateFormat dateFormat;

        HistoryViewHolder(ItemQuizHistoryBinding binding, SimpleDateFormat dateFormat) {
            super(binding.getRoot());
            this.binding = binding;
            this.dateFormat = dateFormat;
        }

        void bind(QuizResult result) {
            binding.tvHistoryCategory.setText(result.getCategoryName());
            String dateLabel = dateFormat.format(new Date(result.getCompletedAt()));
            binding.tvHistoryMeta.setText(
                    result.getDifficultyLabel() + " • "
                            + UiUtils.formatRatio(result.getCorrectAnswers(), result.getTotalQuestions())
                            + " • " + dateLabel);
            binding.tvHistoryAccuracy.setText(UiUtils.formatPercent(result.getAccuracyPercent()));
        }
    }
}
