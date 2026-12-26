package com.culturalflashcards.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.culturalflashcards.app.models.CultureCategory;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.models.QuizResult;
import com.culturalflashcards.app.models.UserProgress;
import com.culturalflashcards.app.utilities.Constants;
import com.culturalflashcards.app.utilities.SampleDataProvider;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite database helper managing categories, flashcards, and user study progress.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Categories columns
    private static final String COL_CAT_ID = "id";
    private static final String COL_CAT_NAME = "name";
    private static final String COL_CAT_REGION = "region";
    private static final String COL_CAT_DESCRIPTION = "description";
    private static final String COL_CAT_COLOR = "accent_color";
    private static final String COL_CAT_ICON_KEY = "icon_key";

    // Flashcards columns
    private static final String COL_CARD_ID = "id";
    private static final String COL_CARD_CATEGORY_ID = "category_id";
    private static final String COL_CARD_CATEGORY_NAME = "category_name";
    private static final String COL_CARD_TERM = "term";
    private static final String COL_CARD_PRONUNCIATION = "pronunciation";
    private static final String COL_CARD_MEANING = "meaning";
    private static final String COL_CARD_NOTE = "cultural_note";
    private static final String COL_CARD_ORIGIN = "origin";
    private static final String COL_CARD_ILLUSTRATION = "illustration_key";
    private static final String COL_CARD_DIFFICULTY = "difficulty";
    private static final String COL_CARD_MASTERED = "mastered";
    private static final String COL_CARD_BOOKMARKED = "bookmarked";
    private static final String COL_CARD_VIEWED = "viewed";

    // Progress columns
    private static final String COL_PROG_ID = "id";
    private static final String COL_PROG_STREAK = "streak_days";
    private static final String COL_PROG_QUIZZES = "quizzes_completed";
    private static final String COL_PROG_CORRECT = "correct_answers";
    private static final String COL_PROG_TOTAL_ANSWERS = "total_answers";
    private static final String COL_PROG_LAST_STUDY = "last_study_ts";

    // Quiz history columns
    private static final String COL_HIST_ID = "id";
    private static final String COL_HIST_CATEGORY = "category_name";
    private static final String COL_HIST_DIFFICULTY = "difficulty_label";
    private static final String COL_HIST_TOTAL = "total_questions";
    private static final String COL_HIST_CORRECT = "correct_answers";
    private static final String COL_HIST_INCORRECT = "incorrect_answers";
    private static final String COL_HIST_ACCURACY = "accuracy_percent";
    private static final String COL_HIST_COMPLETED_AT = "completed_at";

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), Constants.DATABASE_NAME, null, Constants.DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + Constants.TABLE_CATEGORIES + " ("
                + COL_CAT_ID + " INTEGER PRIMARY KEY, "
                + COL_CAT_NAME + " TEXT NOT NULL, "
                + COL_CAT_REGION + " TEXT NOT NULL, "
                + COL_CAT_DESCRIPTION + " TEXT NOT NULL, "
                + COL_CAT_COLOR + " TEXT NOT NULL, "
                + COL_CAT_ICON_KEY + " TEXT NOT NULL DEFAULT ''"
                + ")");

        db.execSQL("CREATE TABLE " + Constants.TABLE_FLASHCARDS + " ("
                + COL_CARD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_CARD_CATEGORY_ID + " INTEGER NOT NULL, "
                + COL_CARD_CATEGORY_NAME + " TEXT NOT NULL DEFAULT '', "
                + COL_CARD_TERM + " TEXT NOT NULL, "
                + COL_CARD_PRONUNCIATION + " TEXT, "
                + COL_CARD_MEANING + " TEXT NOT NULL, "
                + COL_CARD_NOTE + " TEXT, "
                + COL_CARD_ORIGIN + " TEXT, "
                + COL_CARD_ILLUSTRATION + " TEXT NOT NULL DEFAULT '', "
                + COL_CARD_DIFFICULTY + " INTEGER NOT NULL DEFAULT 1, "
                + COL_CARD_MASTERED + " INTEGER NOT NULL DEFAULT 0, "
                + COL_CARD_BOOKMARKED + " INTEGER NOT NULL DEFAULT 0, "
                + COL_CARD_VIEWED + " INTEGER NOT NULL DEFAULT 0, "
                + "FOREIGN KEY(" + COL_CARD_CATEGORY_ID + ") REFERENCES "
                + Constants.TABLE_CATEGORIES + "(" + COL_CAT_ID + ") ON DELETE CASCADE"
                + ")");

        db.execSQL("CREATE TABLE " + Constants.TABLE_PROGRESS + " ("
                + COL_PROG_ID + " INTEGER PRIMARY KEY CHECK(" + COL_PROG_ID + " = 1), "
                + COL_PROG_STREAK + " INTEGER NOT NULL DEFAULT 1, "
                + COL_PROG_QUIZZES + " INTEGER NOT NULL DEFAULT 0, "
                + COL_PROG_CORRECT + " INTEGER NOT NULL DEFAULT 0, "
                + COL_PROG_TOTAL_ANSWERS + " INTEGER NOT NULL DEFAULT 0, "
                + COL_PROG_LAST_STUDY + " INTEGER NOT NULL DEFAULT 0"
                + ")");

        db.execSQL("CREATE TABLE " + Constants.TABLE_QUIZ_HISTORY + " ("
                + COL_HIST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_HIST_CATEGORY + " TEXT NOT NULL, "
                + COL_HIST_DIFFICULTY + " TEXT NOT NULL, "
                + COL_HIST_TOTAL + " INTEGER NOT NULL, "
                + COL_HIST_CORRECT + " INTEGER NOT NULL, "
                + COL_HIST_INCORRECT + " INTEGER NOT NULL, "
                + COL_HIST_ACCURACY + " INTEGER NOT NULL, "
                + COL_HIST_COMPLETED_AT + " INTEGER NOT NULL"
                + ")");

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_QUIZ_HISTORY);
        db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_FLASHCARDS);
        db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_PROGRESS);
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            for (CultureCategory category : SampleDataProvider.getInitialCategories()) {
                ContentValues cv = new ContentValues();
                cv.put(COL_CAT_ID, category.getId());
                cv.put(COL_CAT_NAME, category.getName());
                cv.put(COL_CAT_REGION, category.getRegion());
                cv.put(COL_CAT_DESCRIPTION, category.getDescription());
                cv.put(COL_CAT_COLOR, category.getAccentColorHex());
                cv.put(COL_CAT_ICON_KEY, category.getIconKey());
                db.insert(Constants.TABLE_CATEGORIES, null, cv);
            }

            for (Flashcard card : SampleDataProvider.getInitialFlashcards()) {
                db.insert(Constants.TABLE_FLASHCARDS, null, toFlashcardValues(card));
            }

            ContentValues progressValues = new ContentValues();
            progressValues.put(COL_PROG_ID, 1);
            progressValues.put(COL_PROG_STREAK, 1);
            progressValues.put(COL_PROG_QUIZZES, 0);
            progressValues.put(COL_PROG_CORRECT, 0);
            progressValues.put(COL_PROG_TOTAL_ANSWERS, 0);
            progressValues.put(COL_PROG_LAST_STUDY, System.currentTimeMillis());
            db.insert(Constants.TABLE_PROGRESS, null, progressValues);

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public List<CultureCategory> getAllCategoriesWithStats() {
        List<CultureCategory> result = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT c." + COL_CAT_ID + ", c." + COL_CAT_NAME + ", c." + COL_CAT_REGION
                + ", c." + COL_CAT_DESCRIPTION + ", c." + COL_CAT_COLOR + ", c." + COL_CAT_ICON_KEY
                + ", COUNT(f." + COL_CARD_ID + ") AS card_count"
                + ", SUM(CASE WHEN f." + COL_CARD_MASTERED + " = 1 THEN 1 ELSE 0 END) AS mastered_count"
                + " FROM " + Constants.TABLE_CATEGORIES + " c"
                + " LEFT JOIN " + Constants.TABLE_FLASHCARDS + " f"
                + " ON c." + COL_CAT_ID + " = f." + COL_CARD_CATEGORY_ID
                + " GROUP BY c." + COL_CAT_ID
                + " ORDER BY c." + COL_CAT_ID + " ASC";

        try (Cursor cursor = db.rawQuery(query, null)) {
            while (cursor.moveToNext()) {
                result.add(new CultureCategory(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getInt(6),
                        cursor.getInt(7)
                ));
            }
        }
        return result;
    }

    public CultureCategory getCategoryById(long categoryId) {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT c." + COL_CAT_ID + ", c." + COL_CAT_NAME + ", c." + COL_CAT_REGION
                + ", c." + COL_CAT_DESCRIPTION + ", c." + COL_CAT_COLOR + ", c." + COL_CAT_ICON_KEY
                + ", COUNT(f." + COL_CARD_ID + ") AS card_count"
                + ", SUM(CASE WHEN f." + COL_CARD_MASTERED + " = 1 THEN 1 ELSE 0 END) AS mastered_count"
                + " FROM " + Constants.TABLE_CATEGORIES + " c"
                + " LEFT JOIN " + Constants.TABLE_FLASHCARDS + " f"
                + " ON c." + COL_CAT_ID + " = f." + COL_CARD_CATEGORY_ID
                + " WHERE c." + COL_CAT_ID + " = ?"
                + " GROUP BY c." + COL_CAT_ID;

        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(categoryId)})) {
            if (cursor.moveToFirst()) {
                return new CultureCategory(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getInt(6),
                        cursor.getInt(7)
                );
            }
        }
        return null;
    }

    public List<Flashcard> getAllFlashcards() {
        return queryFlashcards(null, null);
    }

    public List<Flashcard> getFlashcardsByCategory(long categoryId) {
        return queryFlashcards(COL_CARD_CATEGORY_ID + " = ?", new String[]{String.valueOf(categoryId)});
    }

    public List<Flashcard> getBookmarkedFlashcards() {
        return queryFlashcards(COL_CARD_BOOKMARKED + " = 1", null);
    }

    public long insertFlashcard(Flashcard card) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(Constants.TABLE_FLASHCARDS, null, toFlashcardValues(card));
    }

    public boolean updateMastered(long flashcardId, boolean mastered) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CARD_MASTERED, mastered ? 1 : 0);
        int rows = db.update(Constants.TABLE_FLASHCARDS, cv,
                COL_CARD_ID + " = ?", new String[]{String.valueOf(flashcardId)});
        if (rows > 0) {
            touchLastStudy(db);
        }
        return rows > 0;
    }

    public boolean updateBookmarked(long flashcardId, boolean bookmarked) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CARD_BOOKMARKED, bookmarked ? 1 : 0);
        int rows = db.update(Constants.TABLE_FLASHCARDS, cv,
                COL_CARD_ID + " = ?", new String[]{String.valueOf(flashcardId)});
        return rows > 0;
    }

    public boolean markFlashcardViewed(long flashcardId) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CARD_VIEWED, 1);
        int rows = db.update(Constants.TABLE_FLASHCARDS, cv,
                COL_CARD_ID + " = ? AND " + COL_CARD_VIEWED + " = 0",
                new String[]{String.valueOf(flashcardId)});
        if (rows > 0) {
            touchLastStudy(db);
        }
        return rows > 0;
    }

    public void recordQuizResult(int correctCount, int totalCount) {
        recordQuizResult("All Categories", "Any Level", correctCount, totalCount);
    }

    public long recordQuizResult(String categoryName, String difficultyLabel,
                                 int correctCount, int totalCount) {
        SQLiteDatabase db = getWritableDatabase();
        long now = System.currentTimeMillis();
        int incorrectCount = Math.max(0, totalCount - correctCount);
        int accuracy = totalCount > 0 ? Math.round((correctCount * 100f) / totalCount) : 0;

        db.execSQL("UPDATE " + Constants.TABLE_PROGRESS + " SET "
                + COL_PROG_QUIZZES + " = " + COL_PROG_QUIZZES + " + 1, "
                + COL_PROG_CORRECT + " = " + COL_PROG_CORRECT + " + ?, "
                + COL_PROG_TOTAL_ANSWERS + " = " + COL_PROG_TOTAL_ANSWERS + " + ?, "
                + COL_PROG_LAST_STUDY + " = ? "
                + "WHERE " + COL_PROG_ID + " = 1",
                new Object[]{correctCount, totalCount, now});

        ContentValues hist = new ContentValues();
        hist.put(COL_HIST_CATEGORY, categoryName != null ? categoryName : "All");
        hist.put(COL_HIST_DIFFICULTY, difficultyLabel != null ? difficultyLabel : "Any Level");
        hist.put(COL_HIST_TOTAL, totalCount);
        hist.put(COL_HIST_CORRECT, correctCount);
        hist.put(COL_HIST_INCORRECT, incorrectCount);
        hist.put(COL_HIST_ACCURACY, accuracy);
        hist.put(COL_HIST_COMPLETED_AT, now);
        return db.insert(Constants.TABLE_QUIZ_HISTORY, null, hist);
    }

    public List<QuizResult> getRecentQuizResults(int limit) {
        List<QuizResult> results = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                Constants.TABLE_QUIZ_HISTORY,
                null,
                null,
                null,
                null,
                null,
                COL_HIST_COMPLETED_AT + " DESC",
                String.valueOf(limit))) {
            while (cursor.moveToNext()) {
                results.add(new QuizResult(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COL_HIST_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_CATEGORY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_DIFFICULTY)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_HIST_TOTAL)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_HIST_CORRECT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_HIST_INCORRECT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_HIST_ACCURACY)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(COL_HIST_COMPLETED_AT))
                ));
            }
        }
        return results;
    }

    public UserProgress getUserProgress() {
        SQLiteDatabase db = getReadableDatabase();
        int totalCards = countRows(db, "SELECT COUNT(*) FROM " + Constants.TABLE_FLASHCARDS);
        int viewedCards = countRows(db, "SELECT COUNT(*) FROM " + Constants.TABLE_FLASHCARDS
                + " WHERE " + COL_CARD_VIEWED + " = 1");
        int masteredCards = countRows(db, "SELECT COUNT(*) FROM " + Constants.TABLE_FLASHCARDS
                + " WHERE " + COL_CARD_MASTERED + " = 1");
        int bookmarkedCards = countRows(db, "SELECT COUNT(*) FROM " + Constants.TABLE_FLASHCARDS
                + " WHERE " + COL_CARD_BOOKMARKED + " = 1");

        UserProgress progress = new UserProgress();
        progress.setTotalCards(totalCards);
        progress.setViewedCards(viewedCards);
        progress.setMasteredCards(masteredCards);
        progress.setBookmarkedCards(bookmarkedCards);

        try (Cursor cursor = db.rawQuery(
                "SELECT " + COL_PROG_STREAK + ", " + COL_PROG_QUIZZES + ", "
                        + COL_PROG_CORRECT + ", " + COL_PROG_TOTAL_ANSWERS + ", "
                        + COL_PROG_LAST_STUDY + " FROM " + Constants.TABLE_PROGRESS
                        + " WHERE " + COL_PROG_ID + " = 1", null)) {
            if (cursor.moveToFirst()) {
                progress.setStreakDays(cursor.getInt(0));
                progress.setQuizzesCompleted(cursor.getInt(1));
                progress.setCorrectAnswers(cursor.getInt(2));
                progress.setTotalAnswers(cursor.getInt(3));
                progress.setLastStudyTimestamp(cursor.getLong(4));
            }
        }
        return progress;
    }

    public void resetStudyProgress() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues cardValues = new ContentValues();
            cardValues.put(COL_CARD_MASTERED, 0);
            cardValues.put(COL_CARD_BOOKMARKED, 0);
            cardValues.put(COL_CARD_VIEWED, 0);
            db.update(Constants.TABLE_FLASHCARDS, cardValues, null, null);

            ContentValues progValues = new ContentValues();
            progValues.put(COL_PROG_STREAK, 1);
            progValues.put(COL_PROG_QUIZZES, 0);
            progValues.put(COL_PROG_CORRECT, 0);
            progValues.put(COL_PROG_TOTAL_ANSWERS, 0);
            progValues.put(COL_PROG_LAST_STUDY, System.currentTimeMillis());
            db.update(Constants.TABLE_PROGRESS, progValues, COL_PROG_ID + " = 1", null);
            db.delete(Constants.TABLE_QUIZ_HISTORY, null, null);

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private void touchLastStudy(SQLiteDatabase db) {
        ContentValues cv = new ContentValues();
        cv.put(COL_PROG_LAST_STUDY, System.currentTimeMillis());
        db.update(Constants.TABLE_PROGRESS, cv, COL_PROG_ID + " = 1", null);
    }

    private int countRows(SQLiteDatabase db, String query) {
        try (Cursor cursor = db.rawQuery(query, null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    private List<Flashcard> queryFlashcards(String selection, String[] selectionArgs) {
        List<Flashcard> cards = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                Constants.TABLE_FLASHCARDS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                COL_CARD_ID + " ASC")) {
            while (cursor.moveToNext()) {
                cards.add(fromCursor(cursor));
            }
        }
        return cards;
    }

    private Flashcard fromCursor(Cursor cursor) {
        return new Flashcard(
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_CARD_ID)),
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_CARD_CATEGORY_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CARD_CATEGORY_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CARD_TERM)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CARD_PRONUNCIATION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CARD_MEANING)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CARD_NOTE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CARD_ORIGIN)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CARD_ILLUSTRATION)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_CARD_DIFFICULTY)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_CARD_MASTERED)) == 1,
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_CARD_BOOKMARKED)) == 1
        );
    }

    private ContentValues toFlashcardValues(Flashcard card) {
        ContentValues cv = new ContentValues();
        cv.put(COL_CARD_CATEGORY_ID, card.getCategoryId());
        cv.put(COL_CARD_CATEGORY_NAME, card.getCategoryName() != null ? card.getCategoryName() : "");
        cv.put(COL_CARD_TERM, card.getTerm());
        cv.put(COL_CARD_PRONUNCIATION, card.getPronunciation());
        cv.put(COL_CARD_MEANING, card.getMeaning());
        cv.put(COL_CARD_NOTE, card.getCulturalNote());
        cv.put(COL_CARD_ORIGIN, card.getOrigin());
        cv.put(COL_CARD_ILLUSTRATION, card.getIllustrationKey() != null ? card.getIllustrationKey() : "");
        cv.put(COL_CARD_DIFFICULTY, card.getDifficulty());
        cv.put(COL_CARD_MASTERED, card.isMastered() ? 1 : 0);
        cv.put(COL_CARD_BOOKMARKED, card.isBookmarked() ? 1 : 0);
        return cv;
    }
}
