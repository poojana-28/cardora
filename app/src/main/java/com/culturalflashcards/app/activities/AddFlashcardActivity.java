package com.culturalflashcards.app.activities;

import android.os.Bundle;
import android.text.TextUtils;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.database.CulturalRepository;
import com.culturalflashcards.app.databinding.ActivityAddFlashcardBinding;
import com.culturalflashcards.app.models.CultureCategory;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.utilities.UiUtils;
import com.google.android.material.chip.Chip;

import java.util.List;

/**
 * Allows learners to create and persist custom cultural flashcards in SQLite.
 */
public class AddFlashcardActivity extends AppCompatActivity {

    private ActivityAddFlashcardBinding binding;
    private CulturalRepository repository;
    private CultureCategory selectedCategory;
    private int selectedDifficulty = Flashcard.DIFFICULTY_EASY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityAddFlashcardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.addFlashcardRoot, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        repository = CulturalRepository.getInstance(this);
        binding.toolbarAddFlashcard.setNavigationOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed());

        buildCategoryChips();
        buildDifficultyChips();

        binding.btnSaveFlashcard.setOnClickListener(v -> saveFlashcard());
    }

    private void buildCategoryChips() {
        List<CultureCategory> categories = repository.getCategories();
        if (!categories.isEmpty()) {
            selectedCategory = categories.get(0);
        }

        for (CultureCategory category : categories) {
            Chip chip = createStyledChip(category.getName(),
                    selectedCategory != null && category.getId() == selectedCategory.getId());
            chip.setOnClickListener(v -> selectedCategory = category);
            binding.chipGroupAddCategory.addView(chip);
        }
    }

    private void buildDifficultyChips() {
        addDifficultyChip(Flashcard.DIFFICULTY_EASY, getString(R.string.flashcard_difficulty_easy));
        addDifficultyChip(Flashcard.DIFFICULTY_MEDIUM, getString(R.string.flashcard_difficulty_medium));
        addDifficultyChip(Flashcard.DIFFICULTY_HARD, getString(R.string.flashcard_difficulty_hard));
    }

    private void addDifficultyChip(int difficulty, String label) {
        Chip chip = createStyledChip(label, difficulty == selectedDifficulty);
        chip.setOnClickListener(v -> selectedDifficulty = difficulty);
        binding.chipGroupAddDifficulty.addView(chip);
    }

    private Chip createStyledChip(String label, boolean checked) {
        Chip chip = new Chip(this);
        chip.setText(label);
        chip.setCheckable(true);
        chip.setChecked(checked);
        chip.setCheckedIconVisible(false);
        chip.setChipBackgroundColorResource(R.color.chip_bg_selector);
        chip.setTextColor(ContextCompat.getColorStateList(this, R.color.chip_text_selector));
        chip.setChipStrokeColorResource(R.color.chip_stroke_selector);
        chip.setChipStrokeWidthResource(R.dimen.stroke_hairline);
        return chip;
    }

    private void saveFlashcard() {
        String question = textOf(binding.etQuestion);
        String pronunciation = textOf(binding.etPronunciation);
        String shortAnswer = textOf(binding.etShortAnswer);
        String origin = textOf(binding.etOrigin);
        String explanation = textOf(binding.etExplanation);

        if (TextUtils.isEmpty(question)) {
            binding.etQuestion.setError(getString(R.string.add_flashcard_required_error));
            binding.etQuestion.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(shortAnswer)) {
            binding.etShortAnswer.setError(getString(R.string.add_flashcard_required_error));
            binding.etShortAnswer.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(origin)) {
            binding.etOrigin.setError(getString(R.string.add_flashcard_required_error));
            binding.etOrigin.requestFocus();
            return;
        }
        if (selectedCategory == null) {
            UiUtils.showSnackbar(binding.getRoot(), getString(R.string.add_flashcard_required_error));
            return;
        }

        if (TextUtils.isEmpty(explanation)) {
            explanation = shortAnswer;
        }

        Flashcard card = new Flashcard.Builder()
                .category(selectedCategory.getId(), selectedCategory.getName())
                .question(question)
                .pronunciation(pronunciation)
                .shortAnswer(shortAnswer)
                .detailedExplanation(explanation)
                .origin(origin)
                .illustrationKey(selectedCategory.getIconKey())
                .difficulty(selectedDifficulty)
                .build();

        long id = repository.addFlashcard(card);
        if (id > 0) {
            UiUtils.showToast(this, getString(R.string.add_flashcard_saved));
            setResult(RESULT_OK);
            finish();
        } else {
            UiUtils.showSnackbar(binding.getRoot(), getString(R.string.add_flashcard_save_error));
        }
    }

    private String textOf(com.google.android.material.textfield.TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
