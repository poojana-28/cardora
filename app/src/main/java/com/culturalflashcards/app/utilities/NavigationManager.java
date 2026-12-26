package com.culturalflashcards.app.utilities;

import android.content.Context;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.fragments.BaseFragment;
import com.culturalflashcards.app.fragments.FlashcardsFragment;
import com.culturalflashcards.app.fragments.HomeFragment;
import com.culturalflashcards.app.fragments.LearnFragment;
import com.culturalflashcards.app.fragments.ProfileFragment;
import com.culturalflashcards.app.fragments.QuizFragment;

/**
 * Centralized navigation helper managing the five top-level app sections
 * (Home, Flashcards, Quiz, Learn, Profile) with fragment reuse, state
 * restoration, smooth fade transitions, and state-loss protection.
 */
public class NavigationManager {

    private static final String[] ALL_TAGS = {
            Constants.NAV_HOME,
            Constants.NAV_FLASHCARDS,
            Constants.NAV_QUIZ,
            Constants.NAV_LEARN,
            Constants.NAV_PROFILE
    };

    private final FragmentManager fragmentManager;
    @IdRes
    private final int containerId;
    private String currentTag;

    public NavigationManager(@NonNull FragmentManager fragmentManager, @IdRes int containerId) {
        this.fragmentManager = fragmentManager;
        this.containerId = containerId;
    }

    public String getCurrentTag() {
        return currentTag;
    }

    public boolean isAtHome() {
        return Constants.NAV_HOME.equals(currentTag);
    }

    /**
     * Reconciles fragment visibility after configuration change or process restoration
     * so only the active tab is visible and no cached tabs overlap.
     */
    public void restoreState(@NonNull String activeTag) {
        currentTag = activeTag;
        if (fragmentManager.isStateSaved()) {
            return;
        }

        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.setReorderingAllowed(true);
        boolean activeExists = false;

        for (String tag : ALL_TAGS) {
            Fragment fragment = fragmentManager.findFragmentByTag(tag);
            if (fragment != null) {
                if (tag.equals(activeTag)) {
                    transaction.show(fragment);
                    activeExists = true;
                } else {
                    transaction.hide(fragment);
                }
            }
        }

        if (!activeExists) {
            transaction.add(containerId, createFragmentForTag(activeTag), activeTag);
        }

        transaction.commit();
    }

    public String getTagForMenuId(@IdRes int menuItemId) {
        if (menuItemId == R.id.nav_flashcards) {
            return Constants.NAV_FLASHCARDS;
        } else if (menuItemId == R.id.nav_quiz) {
            return Constants.NAV_QUIZ;
        } else if (menuItemId == R.id.nav_learn) {
            return Constants.NAV_LEARN;
        } else if (menuItemId == R.id.nav_profile) {
            return Constants.NAV_PROFILE;
        }
        return Constants.NAV_HOME;
    }

    @IdRes
    public int getMenuIdForTag(String tag) {
        if (Constants.NAV_FLASHCARDS.equals(tag)) {
            return R.id.nav_flashcards;
        } else if (Constants.NAV_QUIZ.equals(tag)) {
            return R.id.nav_quiz;
        } else if (Constants.NAV_LEARN.equals(tag)) {
            return R.id.nav_learn;
        } else if (Constants.NAV_PROFILE.equals(tag)) {
            return R.id.nav_profile;
        }
        return R.id.nav_home;
    }

    public String getTitleForTag(@NonNull Context context, String tag) {
        if (Constants.NAV_FLASHCARDS.equals(tag)) {
            return context.getString(R.string.nav_flashcards);
        } else if (Constants.NAV_QUIZ.equals(tag)) {
            return context.getString(R.string.nav_quiz);
        } else if (Constants.NAV_LEARN.equals(tag)) {
            return context.getString(R.string.nav_learn);
        } else if (Constants.NAV_PROFILE.equals(tag)) {
            return context.getString(R.string.nav_profile);
        }
        return context.getString(R.string.app_name);
    }

    public boolean navigateTo(@NonNull String tag) {
        if (fragmentManager.isStateSaved()) {
            return false;
        }
        if (tag.equals(currentTag) && fragmentManager.findFragmentByTag(tag) != null) {
            return true;
        }

        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.setReorderingAllowed(true);
        if (currentTag != null) {
            transaction.setCustomAnimations(R.anim.nav_fade_in, R.anim.nav_fade_out);
        }

        for (String existingTag : ALL_TAGS) {
            if (!existingTag.equals(tag)) {
                Fragment existing = fragmentManager.findFragmentByTag(existingTag);
                if (existing != null && !existing.isHidden()) {
                    transaction.hide(existing);
                }
            }
        }

        Fragment targetFragment = fragmentManager.findFragmentByTag(tag);
        if (targetFragment == null) {
            targetFragment = createFragmentForTag(tag);
            transaction.add(containerId, targetFragment, tag);
        } else {
            transaction.show(targetFragment);
        }

        currentTag = tag;
        transaction.commit();
        return true;
    }

    /**
     * Dispatches reselection of the currently active tab without recreating its fragment.
     */
    public void handleTabReselected() {
        if (currentTag == null) {
            return;
        }
        Fragment current = fragmentManager.findFragmentByTag(currentTag);
        if (current instanceof BaseFragment) {
            ((BaseFragment<?>) current).onTabReselected();
        }
    }

    @NonNull
    private Fragment createFragmentForTag(@NonNull String tag) {
        if (Constants.NAV_FLASHCARDS.equals(tag)) {
            return new FlashcardsFragment();
        } else if (Constants.NAV_QUIZ.equals(tag)) {
            return new QuizFragment();
        } else if (Constants.NAV_LEARN.equals(tag)) {
            return new LearnFragment();
        } else if (Constants.NAV_PROFILE.equals(tag)) {
            return new ProfileFragment();
        }
        return new HomeFragment();
    }
}
