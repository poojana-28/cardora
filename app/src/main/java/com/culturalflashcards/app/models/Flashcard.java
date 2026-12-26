package com.culturalflashcards.app.models;

/**
 * Represents a single educational cultural flashcard.
 * Supports unique ID, category metadata, question/topic, short answer,
 * detailed explanation, illustration reference, difficulty level, and bookmark status.
 */
public class Flashcard {

    public static final int DIFFICULTY_EASY = 1;
    public static final int DIFFICULTY_MEDIUM = 2;
    public static final int DIFFICULTY_HARD = 3;

    private long id;
    private long categoryId;
    private String categoryName;
    private String term;
    private String pronunciation;
    private String meaning;
    private String culturalNote;
    private String origin;
    private String illustrationKey;
    private int difficulty;
    private boolean mastered;
    private boolean bookmarked;

    public Flashcard() {
    }

    public Flashcard(long id, long categoryId, String term, String pronunciation,
                     String meaning, String culturalNote, String origin,
                     int difficulty, boolean mastered, boolean bookmarked) {
        this(id, categoryId, "", term, pronunciation, meaning, culturalNote,
                origin, "", difficulty, mastered, bookmarked);
    }

    public Flashcard(long id, long categoryId, String categoryName, String term,
                     String pronunciation, String meaning, String culturalNote,
                     String origin, String illustrationKey, int difficulty,
                     boolean mastered, boolean bookmarked) {
        this.id = id;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.term = term;
        this.pronunciation = pronunciation;
        this.meaning = meaning;
        this.culturalNote = culturalNote;
        this.origin = origin;
        this.illustrationKey = illustrationKey;
        this.difficulty = difficulty;
        this.mastered = mastered;
        this.bookmarked = bookmarked;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getTerm() {
        return term;
    }

    public void setTerm(String term) {
        this.term = term;
    }

    /** Alias for question or topic prompt. */
    public String getQuestion() {
        return term;
    }

    public void setQuestion(String question) {
        this.term = question;
    }

    public String getPronunciation() {
        return pronunciation;
    }

    public void setPronunciation(String pronunciation) {
        this.pronunciation = pronunciation;
    }

    public String getMeaning() {
        return meaning;
    }

    public void setMeaning(String meaning) {
        this.meaning = meaning;
    }

    /** Alias for short answer. */
    public String getShortAnswer() {
        return meaning;
    }

    public void setShortAnswer(String shortAnswer) {
        this.meaning = shortAnswer;
    }

    public String getCulturalNote() {
        return culturalNote;
    }

    public void setCulturalNote(String culturalNote) {
        this.culturalNote = culturalNote;
    }

    /** Alias for detailed explanation. */
    public String getDetailedExplanation() {
        return culturalNote;
    }

    public void setDetailedExplanation(String detailedExplanation) {
        this.culturalNote = detailedExplanation;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getIllustrationKey() {
        return illustrationKey;
    }

    public void setIllustrationKey(String illustrationKey) {
        this.illustrationKey = illustrationKey;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;
    }

    public boolean isMastered() {
        return mastered;
    }

    public void setMastered(boolean mastered) {
        this.mastered = mastered;
    }

    public boolean isBookmarked() {
        return bookmarked;
    }

    public void setBookmarked(boolean bookmarked) {
        this.bookmarked = bookmarked;
    }

    public String getDifficultyLabel() {
        if (difficulty == DIFFICULTY_HARD) {
            return "Hard";
        }
        if (difficulty == DIFFICULTY_MEDIUM) {
            return "Medium";
        }
        return "Easy";
    }

    /**
     * Fluent builder for authoring new cultural flashcards cleanly.
     */
    public static class Builder {
        private long id;
        private long categoryId;
        private String categoryName = "";
        private String question = "";
        private String pronunciation = "";
        private String shortAnswer = "";
        private String detailedExplanation = "";
        private String origin = "";
        private String illustrationKey = "";
        private int difficulty = DIFFICULTY_EASY;
        private boolean mastered;
        private boolean bookmarked;

        public Builder id(long id) {
            this.id = id;
            return this;
        }

        public Builder category(long categoryId, String categoryName) {
            this.categoryId = categoryId;
            this.categoryName = categoryName;
            return this;
        }

        public Builder question(String question) {
            this.question = question;
            return this;
        }

        public Builder pronunciation(String pronunciation) {
            this.pronunciation = pronunciation;
            return this;
        }

        public Builder shortAnswer(String shortAnswer) {
            this.shortAnswer = shortAnswer;
            return this;
        }

        public Builder detailedExplanation(String detailedExplanation) {
            this.detailedExplanation = detailedExplanation;
            return this;
        }

        public Builder origin(String origin) {
            this.origin = origin;
            return this;
        }

        public Builder illustrationKey(String illustrationKey) {
            this.illustrationKey = illustrationKey;
            return this;
        }

        public Builder difficulty(int difficulty) {
            this.difficulty = difficulty;
            return this;
        }

        public Builder mastered(boolean mastered) {
            this.mastered = mastered;
            return this;
        }

        public Builder bookmarked(boolean bookmarked) {
            this.bookmarked = bookmarked;
            return this;
        }

        public Flashcard build() {
            return new Flashcard(id, categoryId, categoryName, question, pronunciation,
                    shortAnswer, detailedExplanation, origin, illustrationKey,
                    difficulty, mastered, bookmarked);
        }
    }
}
