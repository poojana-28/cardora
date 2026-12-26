package com.culturalflashcards.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.activities.LearnDetailActivity;
import com.culturalflashcards.app.adapters.LearnLessonAdapter;
import com.culturalflashcards.app.databinding.FragmentLearnBinding;
import com.culturalflashcards.app.models.LearnLesson;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Learn section organizing educational cultural guides across History & Heritage,
 * Festivals, Traditional Food, Clothing & Fashion, Art & Architecture, Music & Dance,
 * and Customs & Traditions.
 */
public class LearnFragment extends BaseFragment<FragmentLearnBinding> {

    private LearnLessonAdapter adapter;
    private List<LearnLesson> allLessons;
    private String selectedTopicCategory = "";

    @NonNull
    @Override
    protected FragmentLearnBinding inflateBinding(@NonNull LayoutInflater inflater,
                                                  @Nullable ViewGroup container) {
        return FragmentLearnBinding.inflate(inflater, container, false);
    }

    @Override
    protected void setupViews(@NonNull View view, @Nullable Bundle savedInstanceState) {
        adapter = new LearnLessonAdapter(lesson ->
                startActivity(LearnDetailActivity.createIntent(requireContext(), lesson.getId())));

        getBinding().rvLessons.setLayoutManager(new LinearLayoutManager(requireContext()));
        getBinding().rvLessons.setAdapter(adapter);

        allLessons = getRepository().getLessons();
        buildCategoryChips();
        refreshCompletedState();
        filterLessons();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isBindingAvailable() && isVisible()) {
            refreshCompletedState();
        }
    }

    @Override
    public void onTabSelected() {
        if (isBindingAvailable()) {
            refreshCompletedState();
        }
    }

    private void refreshCompletedState() {
        Set<Long> completedIds = new HashSet<>();
        for (LearnLesson lesson : allLessons) {
            if (getPreferenceManager().isLessonCompleted(lesson.getId())) {
                completedIds.add(lesson.getId());
            }
        }
        adapter.setCompletedLessonIds(completedIds);
    }

    @Override
    public void onTabReselected() {
        if (isBindingAvailable()) {
            getBinding().rvLessons.smoothScrollToPosition(0);
        }
    }

    private void buildCategoryChips() {
        getBinding().chipGroupLearnCategories.removeAllViews();
        addFilterChip("", getString(R.string.flashcard_filter_all));

        Set<String> categories = new LinkedHashSet<>();
        for (LearnLesson lesson : allLessons) {
            if (lesson.getTopicCategory() != null && !lesson.getTopicCategory().isEmpty()) {
                categories.add(lesson.getTopicCategory());
            }
        }
        for (String topic : categories) {
            addFilterChip(topic, topic);
        }
    }

    private void addFilterChip(String topicKey, String label) {
        Chip chip = new Chip(requireContext());
        chip.setText(label);
        chip.setCheckable(true);
        chip.setChecked(topicKey.equals(selectedTopicCategory));
        chip.setCheckedIconVisible(false);
        chip.setChipBackgroundColorResource(R.color.chip_bg_selector);
        chip.setTextColor(ContextCompat.getColorStateList(requireContext(), R.color.chip_text_selector));
        chip.setChipStrokeColorResource(R.color.chip_stroke_selector);
        chip.setChipStrokeWidthResource(R.dimen.stroke_hairline);
        chip.setOnClickListener(v -> {
            selectedTopicCategory = topicKey;
            filterLessons();
        });
        getBinding().chipGroupLearnCategories.addView(chip);
    }

    private void filterLessons() {
        if (selectedTopicCategory.isEmpty()) {
            adapter.submitList(allLessons);
            return;
        }
        List<LearnLesson> filtered = new ArrayList<>();
        for (LearnLesson lesson : allLessons) {
            if (selectedTopicCategory.equals(lesson.getTopicCategory())) {
                filtered.add(lesson);
            }
        }
        adapter.submitList(filtered);
    }
}
