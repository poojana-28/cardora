package com.culturalflashcards.app.activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.databinding.ActivityMainBinding;
import com.culturalflashcards.app.fragments.FlashcardsFragment;
import com.culturalflashcards.app.utilities.Constants;
import com.culturalflashcards.app.utilities.NavigationHost;
import com.culturalflashcards.app.utilities.NavigationManager;

/**
 * Main host activity coordinating bottom navigation across Home, Flashcards,
 * Quiz, Learn, and Profile sections without destroying fragment state.
 */
public class MainActivity extends AppCompatActivity implements NavigationHost {

    private static final String STATE_CURRENT_TAG = "state_current_tag";

    private ActivityMainBinding binding;
    private NavigationManager navigationManager;
    private boolean updatingBottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.mainContainer, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            binding.bottomNavigation.setPadding(0, 0, 0, systemBars.bottom);
            return insets;
        });

        navigationManager = new NavigationManager(getSupportFragmentManager(), R.id.fragment_container);

        String initialTag = Constants.NAV_HOME;
        if (savedInstanceState != null) {
            initialTag = savedInstanceState.getString(STATE_CURRENT_TAG, Constants.NAV_HOME);
            navigationManager.restoreState(initialTag);
        } else {
            navigationManager.navigateTo(initialTag);
        }

        updateToolbarTitle(initialTag);
        syncBottomNavSelection(initialTag);

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            if (updatingBottomNav) {
                return true;
            }
            String tag = navigationManager.getTagForMenuId(item.getItemId());
            if (navigationManager.navigateTo(tag)) {
                updateToolbarTitle(tag);
                return true;
            }
            return false;
        });

        binding.bottomNavigation.setOnItemReselectedListener(item ->
                navigationManager.handleTabReselected());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!navigationManager.isAtHome()) {
                    navigateToSection(Constants.NAV_HOME);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (navigationManager != null && navigationManager.getCurrentTag() != null) {
            outState.putString(STATE_CURRENT_TAG, navigationManager.getCurrentTag());
        }
    }

    @Override
    public void navigateToSection(String navTag) {
        if (navigationManager == null || navTag == null) {
            return;
        }
        if (navigationManager.navigateTo(navTag)) {
            updateToolbarTitle(navTag);
            syncBottomNavSelection(navTag);
        }
    }

    @Override
    public void openFlashcardsForCategory(long categoryId) {
        if (getSupportFragmentManager().isStateSaved()) {
            return;
        }
        navigateToSection(Constants.NAV_FLASHCARDS);
        getSupportFragmentManager().executePendingTransactions();
        Fragment fragment = getSupportFragmentManager().findFragmentByTag(Constants.NAV_FLASHCARDS);
        if (fragment instanceof FlashcardsFragment) {
            ((FlashcardsFragment) fragment).applyCategoryFilter(categoryId);
        }
    }

    @Override
    public void openSavedFlashcards() {
        if (getSupportFragmentManager().isStateSaved()) {
            return;
        }
        navigateToSection(Constants.NAV_FLASHCARDS);
        getSupportFragmentManager().executePendingTransactions();
        Fragment fragment = getSupportFragmentManager().findFragmentByTag(Constants.NAV_FLASHCARDS);
        if (fragment instanceof FlashcardsFragment) {
            ((FlashcardsFragment) fragment).applySavedFilter();
        }
    }

    private void syncBottomNavSelection(String navTag) {
        int targetItemId = navigationManager.getMenuIdForTag(navTag);
        if (binding.bottomNavigation.getSelectedItemId() != targetItemId) {
            updatingBottomNav = true;
            binding.bottomNavigation.setSelectedItemId(targetItemId);
            updatingBottomNav = false;
        }
    }

    private void updateToolbarTitle(String navTag) {
        binding.topAppBar.setTitle(navigationManager.getTitleForTag(this, navTag));
    }
}
