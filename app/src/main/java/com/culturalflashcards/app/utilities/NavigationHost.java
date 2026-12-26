package com.culturalflashcards.app.utilities;

/**
 * Decouples fragments from MainActivity when triggering section navigation.
 */
public interface NavigationHost {
    void navigateToSection(String navTag);
    void openFlashcardsForCategory(long categoryId);
    void openSavedFlashcards();
}
