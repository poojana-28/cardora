package com.culturalflashcards.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.culturalflashcards.app.adapters.LearnLessonAdapter;
import com.culturalflashcards.app.databinding.FragmentLearnBinding;
import com.culturalflashcards.app.utilities.NavigationHost;

/**
 * Learn section presenting structured cultural guides linked to flashcard decks.
 */
public class LearnFragment extends BaseFragment<FragmentLearnBinding> {

    @NonNull
    @Override
    protected FragmentLearnBinding inflateBinding(@NonNull LayoutInflater inflater,
                                                  @Nullable ViewGroup container) {
        return FragmentLearnBinding.inflate(inflater, container, false);
    }

    @Override
    protected void setupViews(@NonNull View view, @Nullable Bundle savedInstanceState) {
        LearnLessonAdapter adapter = new LearnLessonAdapter(lesson -> {
            if (getActivity() instanceof NavigationHost) {
                ((NavigationHost) getActivity()).openFlashcardsForCategory(lesson.getCategoryId());
            }
        });

        getBinding().rvLessons.setLayoutManager(new LinearLayoutManager(requireContext()));
        getBinding().rvLessons.setAdapter(adapter);
        adapter.submitList(getRepository().getLessons());
    }

    @Override
    public void onTabReselected() {
        if (isBindingAvailable()) {
            getBinding().rvLessons.smoothScrollToPosition(0);
        }
    }
}
