package com.culturalflashcards.app.activities;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.adapters.QuizOptionAdapter;
import com.culturalflashcards.app.database.CulturalRepository;
import com.culturalflashcards.app.databinding.ActivityDailyChallengeBinding;
import com.culturalflashcards.app.models.QuizQuestion;
import com.culturalflashcards.app.utilities.AchievementManager;
import com.culturalflashcards.app.utilities.DailyChallengeManager;
import com.culturalflashcards.app.utilities.UiUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Random;

/**
 * Daily Cultural Challenge activity featuring today's featured question plus
 * Easy (+10), Medium (+20), and Hard (+30) cultural questions with single-claim
 * daily reward enforcement.
 */
public class DailyChallengeActivity extends AppCompatActivity {

    private ActivityDailyChallengeBinding binding;
    private CulturalRepository repository;
    private DailyChallengeManager challengeManager;
    private QuizOptionAdapter optionAdapter;

    private final List<QuizQuestion> questions = new ArrayList<>();
    private int currentIndex;
    private int correctCount;
    private int sessionPoints;
    private boolean answeredCurrent;
    private String todayKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityDailyChallengeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.dailyChallengeRoot, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        repository = CulturalRepository.getInstance(this);
        challengeManager = new DailyChallengeManager();
        todayKey = DailyChallengeManager.getTodayDateKey();

        binding.toolbarDailyChallenge.setNavigationOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed());

        optionAdapter = new QuizOptionAdapter(this::handleAnswerSelected);
        binding.rvChallengeOptions.setLayoutManager(new LinearLayoutManager(this));
        binding.rvChallengeOptions.setAdapter(optionAdapter);

        binding.btnStartDailyChallenge.setOnClickListener(v -> startChallenge());
        binding.btnChallengeNext.setOnClickListener(v -> moveToNext());
        binding.btnChallengeDone.setOnClickListener(v -> finish());

        refreshIntroState();
    }

    private void refreshIntroState() {
        boolean completedToday = repository.isDailyChallengeCompleted(todayKey);
        binding.tvChallengeTotalPointsHeader.setText(
                "Total: " + repository.getTotalPoints() + " pts");

        if (completedToday) {
            binding.tvChallengeStatusBadge.setText(R.string.daily_challenge_status_done);
            binding.cardAlreadyCompleted.setVisibility(View.VISIBLE);
            binding.tvAlreadyCompletedMsg.setText(
                    getString(R.string.daily_challenge_already_claimed)
                            + " (+" + repository.getDailyChallengePointsForDate(todayKey) + " pts earned today)");
            binding.btnStartDailyChallenge.setEnabled(false);
            binding.btnStartDailyChallenge.setAlpha(0.5f);
        } else {
            binding.tvChallengeStatusBadge.setText(R.string.daily_challenge_status_available);
            binding.cardAlreadyCompleted.setVisibility(View.GONE);
            binding.btnStartDailyChallenge.setEnabled(true);
            binding.btnStartDailyChallenge.setAlpha(1f);
        }
    }

    private void startChallenge() {
        if (repository.isDailyChallengeCompleted(todayKey)) {
            refreshIntroState();
            return;
        }

        int dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        questions.clear();
        questions.addAll(challengeManager.buildDailyChallengeQuestions(dayOfYear, new Random()));
        if (questions.isEmpty()) {
            UiUtils.showSnackbar(binding.getRoot(),
                    getString(R.string.daily_challenge_unavailable_error));
            return;
        }

        currentIndex = 0;
        correctCount = 0;
        sessionPoints = 0;

        binding.layoutChallengeIntro.setVisibility(View.GONE);
        binding.cardChallengeResult.setVisibility(View.GONE);
        binding.layoutChallengeActive.setVisibility(View.VISIBLE);
        renderCurrentQuestion();
    }

    private void renderCurrentQuestion() {
        answeredCurrent = false;
        QuizQuestion question = questions.get(currentIndex);
        int total = questions.size();
        int displayNum = currentIndex + 1;
        int pts = DailyChallengeManager.pointsForDifficulty(question.getDifficulty());

        binding.tvChallengeCounter.setText("Challenge " + displayNum + " of " + total);
        binding.tvChallengeLivePoints.setText("Earned: " + sessionPoints + " pts");
        binding.progressChallenge.setMax(total);
        binding.progressChallenge.setProgress(displayNum);

        String tierPrefix = currentIndex == 0
                ? getString(R.string.daily_challenge_featured_tag) + " • "
                : "";
        binding.tvChallengeTierBadge.setText(
                tierPrefix + question.getCategoryName() + " • "
                        + question.getDifficultyLabel() + " (+" + pts + " pts)");
        binding.tvChallengePrompt.setText(question.getQuestion());

        optionAdapter.submitOptions(question.getOptions());
        binding.cardChallengeFeedback.setVisibility(View.GONE);
        binding.btnChallengeNext.setVisibility(View.GONE);
    }

    private void handleAnswerSelected(int selectedIndex) {
        if (answeredCurrent || currentIndex < 0 || currentIndex >= questions.size()) {
            return;
        }
        answeredCurrent = true;

        QuizQuestion question = questions.get(currentIndex);
        boolean correct = question.isCorrect(selectedIndex);
        int pts = DailyChallengeManager.pointsForDifficulty(question.getDifficulty());
        if (correct) {
            correctCount++;
            sessionPoints += pts;
        }

        binding.tvChallengeLivePoints.setText("Earned: " + sessionPoints + " pts");
        optionAdapter.revealAnswer(selectedIndex, question.getCorrectOptionIndex());

        if (correct) {
            binding.tvChallengeFeedbackStatus.setText(
                    getString(R.string.quiz_correct_prefix) + " (+" + pts + " pts)");
            binding.tvChallengeFeedbackStatus.setTextColor(
                    ContextCompat.getColor(this, R.color.status_on_success_container));
            binding.cardChallengeFeedback.setCardBackgroundColor(
                    ContextCompat.getColor(this, R.color.status_success_container));
            binding.cardChallengeFeedback.setStrokeColor(
                    ContextCompat.getColor(this, R.color.status_success));
        } else {
            binding.tvChallengeFeedbackStatus.setText(
                    getString(R.string.quiz_incorrect_prefix) + question.getCorrectAnswer());
            binding.tvChallengeFeedbackStatus.setTextColor(
                    ContextCompat.getColor(this, R.color.status_on_error_container));
            binding.cardChallengeFeedback.setCardBackgroundColor(
                    ContextCompat.getColor(this, R.color.status_error_container));
            binding.cardChallengeFeedback.setStrokeColor(
                    ContextCompat.getColor(this, R.color.status_error));
        }

        binding.tvChallengeFeedback.setText(question.getExplanation());
        binding.cardChallengeFeedback.setVisibility(View.VISIBLE);

        boolean isLast = currentIndex == questions.size() - 1;
        binding.btnChallengeNext.setText(
                isLast ? R.string.daily_challenge_finish : R.string.quiz_next);
        binding.btnChallengeNext.setVisibility(View.VISIBLE);
    }

    private void moveToNext() {
        if (currentIndex < questions.size() - 1) {
            currentIndex++;
            renderCurrentQuestion();
        } else {
            showResultScreen();
        }
    }

    private void showResultScreen() {
        int awarded = challengeManager.claimRewardIfEligible(
                repository, todayKey, correctCount, questions.size(), sessionPoints);
        AchievementManager.evaluateAndSync(repository.getUserProgress(), repository);

        binding.layoutChallengeActive.setVisibility(View.GONE);
        binding.cardChallengeResult.setVisibility(View.VISIBLE);

        binding.tvChallengeEarnedPoints.setText("+" + awarded);
        binding.tvChallengeTotalPoints.setText(String.valueOf(repository.getTotalPoints()));

        int achievementRes;
        if (correctCount == questions.size()) {
            achievementRes = R.string.daily_challenge_achievement_champion;
        } else if (correctCount >= 2) {
            achievementRes = R.string.daily_challenge_achievement_explorer;
        } else {
            achievementRes = R.string.daily_challenge_achievement_learner;
        }
        binding.tvChallengeAchievement.setText(achievementRes);
    }
}
