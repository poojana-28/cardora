package com.culturalflashcards.app.utilities;

import com.culturalflashcards.app.models.QuizQuestion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Pure-Java quiz engine responsible for filtering, randomizing, and shuffling
 * multiple-choice questions without duplicates within a quiz session.
 */
public class QuizEngine {

    private final List<QuizQuestion> questionBank;
    private final Random random;

    public QuizEngine() {
        this(QuizQuestionBank.getAllQuestions(), new Random());
    }

    public QuizEngine(List<QuizQuestion> questionBank, Random random) {
        this.questionBank = questionBank == null ? Collections.emptyList() : questionBank;
        this.random = random == null ? new Random() : random;
    }

    public int countMatchingQuestions(long categoryId, int difficultyFilter) {
        return filterQuestions(categoryId, difficultyFilter).size();
    }

    public List<QuizQuestion> filterQuestions(long categoryId, int difficultyFilter) {
        List<QuizQuestion> matching = new ArrayList<>();
        for (QuizQuestion q : questionBank) {
            if (categoryId > 0 && q.getCategoryId() != categoryId) {
                continue;
            }
            if (difficultyFilter > 0 && q.getDifficulty() != difficultyFilter) {
                continue;
            }
            matching.add(q);
        }
        return matching;
    }

    /**
     * Generates a randomized quiz session with unique questions and shuffled options.
     */
    public List<QuizQuestion> createQuizSession(long categoryId, int difficultyFilter, int maxQuestions) {
        List<QuizQuestion> pool = filterQuestions(categoryId, difficultyFilter);
        if (pool.isEmpty() || maxQuestions <= 0) {
            return Collections.emptyList();
        }

        List<QuizQuestion> shuffledPool = new ArrayList<>(pool);
        Collections.shuffle(shuffledPool, random);

        int count = Math.min(maxQuestions, shuffledPool.size());
        List<QuizQuestion> sessionQuestions = new ArrayList<>(count);
        Set<Long> usedIds = new HashSet<>();

        for (QuizQuestion candidate : shuffledPool) {
            if (sessionQuestions.size() >= count) {
                break;
            }
            if (usedIds.add(candidate.getId())) {
                sessionQuestions.add(shuffleOptions(candidate));
            }
        }
        return sessionQuestions;
    }

    private QuizQuestion shuffleOptions(QuizQuestion original) {
        List<String> originalOptions = original.getOptions();
        if (originalOptions.size() < 2) {
            return original;
        }
        String correctAnswer = original.getCorrectAnswer();
        List<String> shuffledOptions = new ArrayList<>(originalOptions);
        Collections.shuffle(shuffledOptions, random);
        int newCorrectIndex = shuffledOptions.indexOf(correctAnswer);

        return new QuizQuestion(
                original.getId(),
                original.getCategoryId(),
                original.getCategoryName(),
                original.getDifficulty(),
                original.getQuestion(),
                original.getHint(),
                shuffledOptions,
                newCorrectIndex,
                original.getExplanation()
        );
    }
}
