package com.culturalflashcards.app.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.culturalflashcards.app.database.CulturalRepository;
import com.culturalflashcards.app.databinding.ActivityLearnDetailBinding;
import com.culturalflashcards.app.models.LearnLesson;
import com.culturalflashcards.app.utilities.CategoryIconMapper;
import com.culturalflashcards.app.utilities.Constants;

import java.util.List;

/**
 * Detailed educational learning page displaying overview, key cultural highlights,
 * takeaway, and a shortcut to practice related flashcards.
 */
public class LearnDetailActivity extends AppCompatActivity {

    private ActivityLearnDetailBinding binding;

    public static Intent createIntent(Context context, long lessonId) {
        Intent intent = new Intent(context, LearnDetailActivity.class);
        intent.putExtra(Constants.ARG_LESSON_ID, lessonId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityLearnDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.learnDetailRoot, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbarLearnDetail.setNavigationOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed());

        long lessonId = getIntent().getLongExtra(Constants.ARG_LESSON_ID, Constants.INVALID_ID);
        LearnLesson lesson = findLesson(lessonId);
        if (lesson == null) {
            finish();
            return;
        }

        bindLesson(lesson);
    }

    private LearnLesson findLesson(long lessonId) {
        List<LearnLesson> lessons = CulturalRepository.getInstance(this).getLessons();
        for (LearnLesson item : lessons) {
            if (item.getId() == lessonId) {
                return item;
            }
        }
        return null;
    }

    private void bindLesson(LearnLesson lesson) {
        binding.toolbarLearnDetail.setTitle(lesson.getTopicCategory());
        binding.ivLearnDetailIcon.setImageResource(
                CategoryIconMapper.resolveIcon(lesson.getIconKey()));
        binding.tvLearnDetailCategory.setText(lesson.getTopicCategory().toUpperCase());
        binding.tvLearnDetailMeta.setText(
                lesson.getRegion() + " • " + lesson.getLevel()
                        + " • " + lesson.getEstimatedMinutes() + " min read");
        binding.tvLearnDetailTitle.setText(lesson.getTitle());
        binding.tvLearnDetailOverview.setText(lesson.getOverview());
        binding.tvLearnDetailTakeaway.setText(lesson.getTakeaway());

        StringBuilder sb = new StringBuilder();
        List<String> points = lesson.getKeyPoints();
        for (int i = 0; i < points.size(); i++) {
            if (i > 0) {
                sb.append("\n\n");
            }
            sb.append(i + 1).append(". ").append(points.get(i));
        }
        binding.tvLearnDetailPoints.setText(sb.toString());

        binding.btnLearnPracticeCards.setOnClickListener(v ->
                startActivity(CategoryDetailActivity.createIntent(this, lesson.getCategoryId())));
    }
}
