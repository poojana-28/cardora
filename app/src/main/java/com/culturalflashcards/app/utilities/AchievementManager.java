package com.culturalflashcards.app.utilities;

import com.culturalflashcards.app.database.CulturalRepository;
import com.culturalflashcards.app.models.Achievement;
import com.culturalflashcards.app.models.UserProgress;

import java.util.ArrayList;
import java.util.List;

/**
 * Evaluates and persists cultural achievement badges in SQLite automatically when
 * user learning, quiz, category, or daily challenge milestones are reached.
 */
public final class AchievementManager {

    public static final String BADGE_FIRST_STEPS = "first_steps";
    public static final String BADGE_CULTURE_EXPLORER = "culture_explorer";
    public static final String BADGE_KNOWLEDGE_SEEKER = "knowledge_seeker";
    public static final String BADGE_PERFECT_SCORE = "perfect_score";
    public static final String BADGE_CHALLENGE_CHAMPION = "challenge_champion";
    public static final String BADGE_LEARNING_MASTER = "learning_master";

    private AchievementManager() {
        // Utility class
    }

    public static List<Achievement> evaluateAndSync(UserProgress progress, CulturalRepository repository) {
        int quizzes = progress != null ? progress.getQuizzesCompleted() : 0;
        int viewedCards = progress != null ? progress.getViewedCards() : 0;
        int masteredCards = progress != null ? progress.getMasteredCards() : 0;
        int exploredCategories = repository != null ? repository.getExploredCategoriesCount() : 0;
        boolean perfectQuiz = repository != null && repository.hasPerfectQuizAchieved();
        int challenges = repository != null ? repository.getChallengesCompletedCount() : 0;

        List<Achievement> badges = new ArrayList<>(6);

        badges.add(buildBadge(repository, BADGE_FIRST_STEPS,
                "First Steps", "Complete your first quiz",
                Math.min(1, quizzes) + " / 1 quiz", quizzes >= 1));

        badges.add(buildBadge(repository, BADGE_CULTURE_EXPLORER,
                "Culture Explorer", "Explore 5 cultural categories",
                Math.min(5, exploredCategories) + " / 5 categories", exploredCategories >= 5));

        badges.add(buildBadge(repository, BADGE_KNOWLEDGE_SEEKER,
                "Knowledge Seeker", "Study 20 flashcards",
                Math.min(20, viewedCards) + " / 20 studied", viewedCards >= 20));

        badges.add(buildBadge(repository, BADGE_PERFECT_SCORE,
                "Perfect Score", "Get 100% in a quiz",
                perfectQuiz ? "100% achieved" : "Score 100% once", perfectQuiz));

        badges.add(buildBadge(repository, BADGE_CHALLENGE_CHAMPION,
                "Challenge Champion", "Complete 5 daily challenges",
                Math.min(5, challenges) + " / 5 challenges", challenges >= 5));

        badges.add(buildBadge(repository, BADGE_LEARNING_MASTER,
                "Learning Master", "Complete 50 flashcards",
                Math.min(50, masteredCards) + " / 50 completed", masteredCards >= 50));

        return badges;
    }

    private static Achievement buildBadge(CulturalRepository repository, String id, String title,
                                          String description, String progressLabel,
                                          boolean conditionMet) {
        boolean alreadyUnlocked = repository != null && repository.isAchievementUnlocked(id);
        boolean unlocked = alreadyUnlocked || conditionMet;
        if (conditionMet && repository != null && !alreadyUnlocked) {
            repository.unlockAchievement(id, title, description);
        }
        return new Achievement(id, title, description, unlocked ? "Unlocked" : progressLabel, unlocked);
    }
}
