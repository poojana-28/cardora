package com.culturalflashcards.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.culturalflashcards.app.models.CultureCategory;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.models.QuizQuestion;
import com.culturalflashcards.app.models.UserProgress;
import com.culturalflashcards.app.utilities.CategoryIconMapper;
import com.culturalflashcards.app.utilities.Constants;
import com.culturalflashcards.app.utilities.SampleDataProvider;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

/**
 * Local unit tests verifying core models, sample data, and progress math.
 */
public class ExampleUnitTest {

    @Test
    public void databaseName_isConfigured() {
        assertEquals("cultural_flashcards.db", Constants.DATABASE_NAME);
    }

    @Test
    public void categoryProgressPercent_calculatesCorrectly() {
        CultureCategory category = new CultureCategory(1, "Greetings", "Global",
                "Desc", "#9C4221", 4, 1);
        assertEquals(25, category.getProgressPercent());
    }

    @Test
    public void userProgress_calculatesMasteryAndAccuracy() {
        UserProgress progress = new UserProgress(12, 6, 2, 3, 2, 8, 10, 0L);
        assertEquals(50, progress.getMasteryPercent());
        assertEquals(80, progress.getQuizAccuracyPercent());
    }

    @Test
    public void quizQuestion_validatesSelectedOption() {
        QuizQuestion question = new QuizQuestion(1L, "Prompt", "Hint",
                Arrays.asList("A", "B", "C", "D"), 1, "Note");
        assertTrue(question.isCorrect(1));
        assertFalse(question.isCorrect(0));
    }

    @Test
    public void sampleData_isPopulated() {
        List<CultureCategory> categories = SampleDataProvider.getInitialCategories();
        assertEquals(10, categories.size());
        for (CultureCategory category : categories) {
            assertTrue(CategoryIconMapper.resolveIcon(category.getIconKey()) != 0);
        }
        List<Flashcard> flashcards = SampleDataProvider.getInitialFlashcards();
        assertTrue(flashcards.size() >= 40);
        for (Flashcard card : flashcards) {
            assertTrue(card.getCategoryId() >= 1 && card.getCategoryId() <= 10);
            assertFalse(card.getCategoryName().isEmpty());
            assertFalse(card.getQuestion().isEmpty());
            assertFalse(card.getShortAnswer().isEmpty());
            assertFalse(card.getDetailedExplanation().isEmpty());
            assertFalse(card.getIllustrationKey().isEmpty());
        }
        assertFalse(SampleDataProvider.getStarterLessons().isEmpty());
        assertFalse(SampleDataProvider.getDailyFacts().isEmpty());
        assertTrue(SampleDataProvider.getDailyFactOfTheDay() != null);
        assertEquals("Hard", new Flashcard(0, 1, "T", "p", "m", "n", "o",
                Flashcard.DIFFICULTY_HARD, false, false).getDifficultyLabel());
    }
}
