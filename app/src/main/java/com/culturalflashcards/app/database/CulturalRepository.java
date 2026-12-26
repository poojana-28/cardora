package com.culturalflashcards.app.database;

import android.content.Context;

import com.culturalflashcards.app.models.CultureCategory;
import com.culturalflashcards.app.models.DailyFact;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.models.LearnLesson;
import com.culturalflashcards.app.models.QuizQuestion;
import com.culturalflashcards.app.models.UserProgress;
import com.culturalflashcards.app.utilities.SampleDataProvider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Single repository facade decoupling UI fragments from direct SQLite queries.
 */
public class CulturalRepository {

    private static volatile CulturalRepository instance;
    private final DatabaseHelper databaseHelper;
    private int dataVersion;

    private CulturalRepository(Context context) {
        this.databaseHelper = new DatabaseHelper(context);
    }

    public static CulturalRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (CulturalRepository.class) {
                if (instance == null) {
                    instance = new CulturalRepository(context);
                }
            }
        }
        return instance;
    }

    public List<CultureCategory> getCategories() {
        return databaseHelper.getAllCategoriesWithStats();
    }

    public CultureCategory getCategoryById(long categoryId) {
        return databaseHelper.getCategoryById(categoryId);
    }

    public List<Flashcard> getAllFlashcards() {
        return databaseHelper.getAllFlashcards();
    }

    public List<Flashcard> getFlashcardsByCategory(long categoryId) {
        return databaseHelper.getFlashcardsByCategory(categoryId);
    }

    public List<Flashcard> getBookmarkedFlashcards() {
        return databaseHelper.getBookmarkedFlashcards();
    }

    /**
     * Filters flashcards by category/saved state, difficulty level (0 = any), and search query.
     */
    public List<Flashcard> filterFlashcards(long categoryId, boolean savedOnly,
                                            int difficultyFilter, String query) {
        List<Flashcard> base;
        if (savedOnly) {
            base = databaseHelper.getBookmarkedFlashcards();
        } else if (categoryId > 0) {
            base = databaseHelper.getFlashcardsByCategory(categoryId);
        } else {
            base = databaseHelper.getAllFlashcards();
        }

        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        if (difficultyFilter <= 0 && normalizedQuery.isEmpty()) {
            return base;
        }

        List<Flashcard> filtered = new ArrayList<>();
        for (Flashcard card : base) {
            if (difficultyFilter > 0 && card.getDifficulty() != difficultyFilter) {
                continue;
            }
            if (!normalizedQuery.isEmpty()) {
                boolean matches = containsIgnoreCase(card.getQuestion(), normalizedQuery)
                        || containsIgnoreCase(card.getShortAnswer(), normalizedQuery)
                        || containsIgnoreCase(card.getOrigin(), normalizedQuery)
                        || containsIgnoreCase(card.getCategoryName(), normalizedQuery);
                if (!matches) {
                    continue;
                }
            }
            filtered.add(card);
        }
        return filtered;
    }

    private boolean containsIgnoreCase(String value, String lowerQuery) {
        return value != null && value.toLowerCase().contains(lowerQuery);
    }

    public long addFlashcard(Flashcard flashcard) {
        long id = databaseHelper.insertFlashcard(flashcard);
        if (id > 0) {
            dataVersion++;
        }
        return id;
    }

    public boolean toggleMastered(long flashcardId, boolean mastered) {
        boolean updated = databaseHelper.updateMastered(flashcardId, mastered);
        if (updated) {
            dataVersion++;
        }
        return updated;
    }

    public boolean toggleBookmarked(long flashcardId, boolean bookmarked) {
        boolean updated = databaseHelper.updateBookmarked(flashcardId, bookmarked);
        if (updated) {
            dataVersion++;
        }
        return updated;
    }

    public UserProgress getUserProgress() {
        return databaseHelper.getUserProgress();
    }

    public void recordQuizResult(int correct, int total) {
        databaseHelper.recordQuizResult(correct, total);
    }

    public int getDataVersion() {
        return dataVersion;
    }

    public void resetStudyProgress() {
        databaseHelper.resetStudyProgress();
        dataVersion++;
    }

    public List<LearnLesson> getLessons() {
        return SampleDataProvider.getStarterLessons();
    }

    public DailyFact getDailyFact() {
        return SampleDataProvider.getDailyFactOfTheDay();
    }

    public List<Flashcard> getFeaturedFlashcards(int limit) {
        List<Flashcard> all = databaseHelper.getAllFlashcards();
        if (all.size() <= limit) {
            return all;
        }
        return new ArrayList<>(all.subList(0, limit));
    }

    public Flashcard getNextUnmasteredFlashcard() {
        for (Flashcard card : databaseHelper.getAllFlashcards()) {
            if (!card.isMastered()) {
                return card;
            }
        }
        return null;
    }

    /**
     * Generates a shuffled list of multiple-choice questions from stored flashcards.
     */
    public List<QuizQuestion> buildQuizQuestions(int maxQuestions) {
        return buildQuizQuestions(0L, 0, maxQuestions);
    }

    /**
     * Generates a shuffled list of multiple-choice questions filtered by category (0 = all)
     * and difficulty level (0 = any). Distractors fall back to the full pool if needed.
     */
    public List<QuizQuestion> buildQuizQuestions(long categoryId, int difficultyFilter, int maxQuestions) {
        List<Flashcard> allCards = databaseHelper.getAllFlashcards();
        if (allCards.size() < 2) {
            return Collections.emptyList();
        }

        List<Flashcard> pool = filterFlashcards(categoryId, false, difficultyFilter, null);
        if (pool.isEmpty()) {
            return Collections.emptyList();
        }

        List<Flashcard> shuffled = new ArrayList<>(pool);
        Collections.shuffle(shuffled, new Random());

        int count = Math.min(maxQuestions, shuffled.size());
        List<QuizQuestion> questions = new ArrayList<>(count);
        Random random = new Random();

        for (int i = 0; i < count; i++) {
            Flashcard target = shuffled.get(i);
            List<String> options = new ArrayList<>();
            options.add(target.getMeaning());

            List<Flashcard> distractorPool = new ArrayList<>(allCards);
            Collections.shuffle(distractorPool, random);
            for (Flashcard candidate : distractorPool) {
                if (options.size() >= Math.min(4, allCards.size())) {
                    break;
                }
                if (candidate.getId() != target.getId()
                        && !options.contains(candidate.getMeaning())) {
                    options.add(candidate.getMeaning());
                }
            }

            Collections.shuffle(options, random);
            int correctIndex = options.indexOf(target.getMeaning());

            String hint = target.getOrigin() + " • " + target.getDifficultyLabel();
            String explanation = target.getTerm() + " — " + target.getCulturalNote();

            questions.add(new QuizQuestion(
                    target.getId(),
                    "What does \"" + target.getTerm() + "\" mean?",
                    hint,
                    options,
                    correctIndex,
                    explanation
            ));
        }
        return questions;
    }
}
