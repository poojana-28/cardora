package com.culturalflashcards.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.culturalflashcards.app.databinding.ItemLearnLessonBinding;
import com.culturalflashcards.app.models.LearnLesson;
import com.culturalflashcards.app.utilities.CategoryIconMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * Reusable RecyclerView adapter for displaying categorized cultural learning cards.
 */
public class LearnLessonAdapter extends RecyclerView.Adapter<LearnLessonAdapter.LessonViewHolder> {

    public interface OnLessonClickListener {
        void onLessonClick(LearnLesson lesson);
    }

    private final List<LearnLesson> items = new ArrayList<>();
    private final OnLessonClickListener listener;

    public LearnLessonAdapter(OnLessonClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<LearnLesson> lessons) {
        items.clear();
        if (lessons != null) {
            items.addAll(lessons);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LessonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLearnLessonBinding binding = ItemLearnLessonBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LessonViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LessonViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class LessonViewHolder extends RecyclerView.ViewHolder {

        private final ItemLearnLessonBinding binding;

        LessonViewHolder(ItemLearnLessonBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(LearnLesson lesson, OnLessonClickListener listener) {
            binding.ivLessonIcon.setImageResource(
                    CategoryIconMapper.resolveIcon(lesson.getIconKey()));
            binding.tvLessonCategoryBadge.setText(lesson.getTopicCategory());
            binding.tvLessonTitle.setText(lesson.getTitle());
            binding.tvLessonMeta.setText(
                    lesson.getRegion() + " • " + lesson.getLevel()
                            + " • " + lesson.getEstimatedMinutes() + " min");
            binding.tvLessonSummary.setText(lesson.getSummary());

            binding.btnStartLesson.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onLessonClick(lesson);
                }
            });
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onLessonClick(lesson);
                }
            });
        }
    }
}
