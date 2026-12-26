package com.culturalflashcards.app.utilities;

import com.culturalflashcards.app.database.CulturalRepository;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.models.QuizQuestion;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * Coordinates the Daily Cultural Challenge: selects today's featured question plus
 * Easy, Medium, and Hard random cultural questions, computes difficulty points,
 * and prevents claiming rewards twice on the same calendar day.
 */
public class DailyChallengeManager {

    public static final int POINTS_EASY = 10;
    public static final int POINTS_MEDIUM = 20;
    public static final int POINTS_HARD = 30;

    private final List<QuizQuestion> questionBank;

    public DailyChallengeManager() {
        this(QuizQuestionBank.getAllQuestions());
    }

    public DailyChallengeManager(List<QuizQuestion> questionBank) {
        this.questionBank = questionBank == null ? Collections.emptyList() : questionBank;
    }

    public static String getTodayDateKey() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return sdf.format(Calendar.getInstance().getTime());
    }

    public static int pointsForDifficulty(int difficulty) {
        if (difficulty == Flashcard.DIFFICULTY_HARD) {
            return POINTS_HARD;
        }
        if (difficulty == Flashcard.DIFFICULTY_MEDIUM) {
            return POINTS_MEDIUM;
        }
        return POINTS_EASY;
    }

    /**
     * Builds a 3-question daily challenge (Easy, Medium, Hard) with no duplicates.
     * The first question acts as today's featured cultural question (seeded by day of year).
     */
    public List<QuizQuestion> buildDailyChallengeQuestions(int dayOfYear, Random random) {
        if (questionBank.isEmpty()) {
            return Collections.emptyList();
        }
        Random rng = random == null ? new Random() : random;
        List<QuizQuestion> result = new ArrayList<>(3);
        Set<Long> usedIds = new HashSet<>();

        QuizQuestion easy = pickByDifficulty(Flashcard.DIFFICULTY_EASY, dayOfYear, usedIds, rng, true);
        if (easy != null) {
            usedIds.add(easy.getId());
            result.add(shuffleOptions(easy, rng));
        }

        QuizQuestion medium = pickByDifficulty(Flashcard.DIFFICULTY_MEDIUM, dayOfYear, usedIds, rng, false);
        if (medium != null) {
            usedIds.add(medium.getId());
            result.add(shuffleOptions(medium, rng));
        }

        QuizQuestion hard = pickByDifficulty(Flashcard.DIFFICULTY_HARD, dayOfYear, usedIds, rng, false);
        if (hard != null) {
            usedIds.add(hard.getId());
            result.add(shuffleOptions(hard, rng));
        }

        return result;
    }

    private QuizQuestion pickByDifficulty(int difficulty, int dayOfYear,
                                          Set<Long> usedIds, Random rng, boolean deterministic) {
        List<QuizQuestion> candidates = new ArrayList<>();
        for (QuizQuestion q : questionBank) {
            if (q.getDifficulty() == difficulty && !usedIds.contains(q.getId())) {
                candidates.add(q);
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        if (deterministic) {
            return candidates.get(Math.abs(dayOfYear) % candidates.size());
        }
        return candidates.get(rng.nextInt(candidates.size()));
    }

    private QuizQuestion shuffleOptions(QuizQuestion original, Random rng) {
        String correctAnswer = original.getCorrectAnswer();
        List<String> shuffled = new ArrayList<>(original.getOptions());
        Collections.shuffle(shuffled, rng);
        int newCorrectIndex = shuffled.indexOf(correctAnswer);
        return new QuizQuestion(
                original.getId(),
                original.getCategoryId(),
                original.getCategoryName(),
                original.getDifficulty(),
                original.getQuestion(),
                original.getHint(),
                shuffled,
                newCorrectIndex,
                original.getExplanation()
        );
    }

    /**
     * Awards points only if today's challenge has not already been completed.
     * Returns the actual points awarded (0 if already claimed today).
     */
    public int claimRewardIfEligible(CulturalRepository repository, String dateKey,
                                     int correctCount, int totalQuestions, int earnedPoints) {
        if (repository == null || dateKey == null) {
            return 0;
        }
        boolean newlyRecorded = repository.recordDailyChallengeCompletion(
                dateKey, correctCount, totalQuestions, earnedPoints);
        return newlyRecorded ? Math.max(0, earnedPoints) : 0;
    }
}
