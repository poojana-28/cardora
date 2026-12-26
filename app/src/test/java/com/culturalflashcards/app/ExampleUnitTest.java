package com.culturalflashcards.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.culturalflashcards.app.models.CultureCategory;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.models.LearnLesson;
import com.culturalflashcards.app.models.QuizQuestion;
import com.culturalflashcards.app.models.QuizResult;
import com.culturalflashcards.app.models.UserProgress;
import com.culturalflashcards.app.utilities.CategoryIconMapper;
import com.culturalflashcards.app.utilities.Constants;
import com.culturalflashcards.app.utilities.DailyChallengeManager;
import com.culturalflashcards.app.utilities.QuizEngine;
import com.culturalflashcards.app.utilities.QuizQuestionBank;
import com.culturalflashcards.app.utilities.SampleDataProvider;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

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
        UserProgress progress = new UserProgress(40, 20, 10, 2, 3, 2, 8, 10, 0L);
        assertEquals(50, progress.getViewedPercent());
        assertEquals(25, progress.getMasteryPercent());
        assertEquals(80, progress.getQuizAccuracyPercent());
        assertEquals(2, progress.getIncorrectAnswers());

        QuizResult result = new QuizResult(1L, "Indian Culture", "Easy", 5, 4, 1, 80, 1000L);
        assertEquals(5, result.getTotalQuestions());
        assertEquals(4, result.getCorrectAnswers());
        assertEquals(1, result.getIncorrectAnswers());
        assertEquals(80, result.getAccuracyPercent());
    }

    @Test
    public void quizQuestion_validatesSelectedOption() {
        QuizQuestion question = new QuizQuestion(1L, "Prompt", "Hint",
                Arrays.asList("A", "B", "C", "D"), 1, "Note");
        assertTrue(question.isCorrect(1));
        assertFalse(question.isCorrect(0));
        assertEquals("B", question.getCorrectAnswer());
    }

    @Test
    public void quizQuestionBank_has60ValidQuestions() {
        List<QuizQuestion> bank = QuizQuestionBank.getAllQuestions();
        assertTrue(bank.size() >= 60);
        Set<Long> ids = new HashSet<>();
        for (QuizQuestion q : bank) {
            assertTrue(ids.add(q.getId()));
            assertEquals(4, q.getOptions().size());
            assertTrue(q.getCorrectOptionIndex() >= 0 && q.getCorrectOptionIndex() < 4);
            assertFalse(q.getQuestion().isEmpty());
            assertFalse(q.getExplanation().isEmpty());
            assertFalse(q.getCategoryName().isEmpty());
            assertTrue(q.getCategoryId() >= 1 && q.getCategoryId() <= 10);
        }
    }

    @Test
    public void quizEngine_filtersAndPreventsDuplicates() {
        QuizEngine engine = new QuizEngine(QuizQuestionBank.getAllQuestions(), new Random(42));
        List<QuizQuestion> session = engine.createQuizSession(0L, 0, 15);
        assertEquals(15, session.size());
        Set<Long> seenIds = new HashSet<>();
        for (QuizQuestion q : session) {
            assertTrue(seenIds.add(q.getId()));
        }

        List<QuizQuestion> filtered = engine.createQuizSession(1L, Flashcard.DIFFICULTY_MEDIUM, 10);
        assertFalse(filtered.isEmpty());
        for (QuizQuestion q : filtered) {
            assertEquals(1L, q.getCategoryId());
            assertEquals(Flashcard.DIFFICULTY_MEDIUM, q.getDifficulty());
            assertEquals(q.getOptions().get(q.getCorrectOptionIndex()), q.getCorrectAnswer());
        }
    }

    @Test
    public void dailyChallengeManager_buildsTieredQuestionsAndPoints() {
        DailyChallengeManager manager = new DailyChallengeManager(QuizQuestionBank.getAllQuestions());
        List<QuizQuestion> daily = manager.buildDailyChallengeQuestions(120, new Random(7));
        assertEquals(3, daily.size());
        assertEquals(Flashcard.DIFFICULTY_EASY, daily.get(0).getDifficulty());
        assertEquals(Flashcard.DIFFICULTY_MEDIUM, daily.get(1).getDifficulty());
        assertEquals(Flashcard.DIFFICULTY_HARD, daily.get(2).getDifficulty());
        assertEquals(10, DailyChallengeManager.pointsForDifficulty(Flashcard.DIFFICULTY_EASY));
        assertEquals(20, DailyChallengeManager.pointsForDifficulty(Flashcard.DIFFICULTY_MEDIUM));
        assertEquals(30, DailyChallengeManager.pointsForDifficulty(Flashcard.DIFFICULTY_HARD));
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
        List<LearnLesson> lessons = SampleDataProvider.getStarterLessons();
        assertEquals(7, lessons.size());
        for (LearnLesson lesson : lessons) {
            assertFalse(lesson.getTopicCategory().isEmpty());
            assertFalse(lesson.getOverview().isEmpty());
            assertFalse(lesson.getKeyPoints().isEmpty());
            assertFalse(lesson.getCulturalExamples().isEmpty());
            assertFalse(lesson.getInterestingInfo().isEmpty());
            assertFalse(lesson.getRelatedLessonIds().isEmpty());
            assertFalse(lesson.getTakeaway().isEmpty());
        }
        assertFalse(SampleDataProvider.getDailyFacts().isEmpty());
        assertTrue(SampleDataProvider.getDailyFactOfTheDay() != null);
        assertEquals("Hard", new Flashcard(0, 1, "T", "p", "m", "n", "o",
                Flashcard.DIFFICULTY_HARD, false, false).getDifficultyLabel());
    }
}
