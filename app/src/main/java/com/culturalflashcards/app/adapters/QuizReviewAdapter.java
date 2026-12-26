package com.culturalflashcards.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.databinding.ItemQuizReviewBinding;
import com.culturalflashcards.app.models.QuizReviewItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays each answered quiz question, user selection, correct answer, and explanation.
 */
public class QuizReviewAdapter extends RecyclerView.Adapter<QuizReviewAdapter.ReviewViewHolder> {

    private final List<QuizReviewItem> items = new ArrayList<>();

    public void submitList(List<QuizReviewItem> reviewItems) {
        items.clear();
        if (reviewItems != null) {
            items.addAll(reviewItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemQuizReviewBinding binding = ItemQuizReviewBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ReviewViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {

        private final ItemQuizReviewBinding binding;

        ReviewViewHolder(ItemQuizReviewBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(QuizReviewItem item) {
            Context context = binding.getRoot().getContext();
            binding.tvReviewNumber.setText("Q" + item.getQuestionNumber());
            binding.tvReviewQuestion.setText(item.getQuestion());
            binding.tvReviewSelected.setText("Your answer: " + item.getSelectedAnswer());
            binding.tvReviewExplanation.setText(item.getExplanation());

            if (item.isCorrect()) {
                binding.tvReviewStatus.setText("Correct");
                binding.tvReviewStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.status_on_success_container));
                binding.cardReviewItem.setStrokeColor(
                        ContextCompat.getColor(context, R.color.status_success));
                binding.tvReviewCorrect.setVisibility(View.GONE);
            } else {
                binding.tvReviewStatus.setText("Incorrect");
                binding.tvReviewStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.status_on_error_container));
                binding.cardReviewItem.setStrokeColor(
                        ContextCompat.getColor(context, R.color.status_error));
                binding.tvReviewCorrect.setText("Correct answer: " + item.getCorrectAnswer());
                binding.tvReviewCorrect.setVisibility(View.VISIBLE);
            }
        }
    }
}
