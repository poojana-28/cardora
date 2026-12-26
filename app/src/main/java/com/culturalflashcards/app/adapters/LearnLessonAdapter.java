package com.culturalflashcards.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.culturalflashcards.app.databinding.ItemLearnLessonBinding;
import com.culturalflashcards.app.models.LearnLesson;
import com.culturalflashcards.app.utilities.CategoryIconMapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Reusable RecyclerView adapter for displaying categorized cultural learning cards.
 */
public class LearnLessonAdapter extends RecyclerView.Adapter<LearnLessonAdapter.LessonViewHolder> {

    public interface OnLessonClickListener {
        void onLessonClick(LearnLesson lesson);
    }

    private final List<LearnLesson> items = new ArrayList<>();
    private final Set<Long> completedIds = new HashSet<>();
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

    public void setCompletedLessonIds(Set<Long> ids) {
        completedIds.clear();
        if (ids != null) {
            completedIds.addAll(ids);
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
        LearnLesson lesson = items.get(position);
        holder.bind(lesson, completedIds.contains(lesson.getId()), listener);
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

        void bind(LearnLesson lesson, boolean completed, OnLessonClickListener listener) {
            binding.ivLessonIcon.setImageResource(
                    CategoryIconMapper.resolveIcon(lesson.getIconKey()));
            binding.tvLessonCategoryBadge.setText(lesson.getTopicCategory());
            binding.tvLessonCompletedBadge.setVisibility(completed ? View.VISIBLE : View.GONE);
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
