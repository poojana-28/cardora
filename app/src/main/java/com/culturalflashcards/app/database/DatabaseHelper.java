package com.culturalflashcards.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.culturalflashcards.app.models.CultureCategory;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.models.QuizResult;
import com.culturalflashcards.app.models.UserProgress;
import com.culturalflashcards.app.utilities.AchievementManager;
import com.culturalflashcards.app.utilities.Constants;
import com.culturalflashcards.app.utilities.SampleDataProvider;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * SQLite database helper managing categories, flashcards, bookmarks, quiz results,
 * learning progress, completed activities, daily challenges, and achievements.
 * Provides reusable CRUD operations, safe schema upgrades, and duplicate-free seeding.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";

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

    // Bookmarks columns
    private static final String COL_BM_ID = "id";
    private static final String COL_BM_FLASHCARD_ID = "flashcard_id";
    private static final String COL_BM_CREATED_AT = "created_at";

    // Progress columns
    private static final String COL_PROG_ID = "id";
    private static final String COL_PROG_STREAK = "streak_days";
    private static final String COL_PROG_QUIZZES = "quizzes_completed";
    private static final String COL_PROG_CORRECT = "correct_answers";
    private static final String COL_PROG_TOTAL_ANSWERS = "total_answers";
    private static final String COL_PROG_TOTAL_POINTS = "total_points";
    private static final String COL_PROG_PERFECT_QUIZ = "perfect_quiz_achieved";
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

    // Daily challenges columns
    private static final String COL_DC_ID = "id";
    private static final String COL_DC_DATE = "challenge_date";
    private static final String COL_DC_CORRECT = "correct_count";
    private static final String COL_DC_TOTAL = "total_questions";
    private static final String COL_DC_POINTS = "points_earned";
    private static final String COL_DC_COMPLETED_AT = "completed_at";

    // Achievements columns
    private static final String COL_ACH_ID = "id";
    private static final String COL_ACH_TITLE = "title";
    private static final String COL_ACH_DESCRIPTION = "description";
    private static final String COL_ACH_UNLOCKED = "unlocked";
    private static final String COL_ACH_UNLOCKED_AT = "unlocked_at";

    // Completed lessons columns
    private static final String COL_CL_LESSON_ID = "lesson_id";
    private static final String COL_CL_COMPLETED_AT = "completed_at";

    // Explored categories columns
    private static final String COL_EC_CATEGORY_ID = "category_id";
    private static final String COL_EC_EXPLORED_AT = "explored_at";

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), Constants.DATABASE_NAME, null, Constants.DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        try {
            db.setForeignKeyConstraintsEnabled(true);
        } catch (IllegalStateException e) {
            Log.e(TAG, "Failed to enable foreign key constraints", e);
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            createCoreTables(db);
            createExtendedTables(db);
            seedInitialData(db);
            db.setTransactionSuccessful();
        } catch (SQLException e) {
            Log.e(TAG, "Error creating database schema", e);
            throw e;
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.i(TAG, "Upgrading database from version " + oldVersion + " to " + newVersion);
        db.beginTransaction();
        try {
            if (oldVersion < 5) {
                // Legacy versions before v5 did not have all core columns; ensure core tables exist
                createCoreTables(db);
                seedInitialData(db);
            }
            if (oldVersion < 6) {
                createExtendedTables(db);
                ensureColumnExists(db, Constants.TABLE_PROGRESS, COL_PROG_TOTAL_POINTS,
                        "INTEGER NOT NULL DEFAULT 0");
                ensureColumnExists(db, Constants.TABLE_PROGRESS, COL_PROG_PERFECT_QUIZ,
                        "INTEGER NOT NULL DEFAULT 0");
                backfillBookmarksFromFlashcards(db);
                ensureDefaultProgressRow(db);
                seedAchievementDefinitions(db);
            }
            db.setTransactionSuccessful();
        } catch (SQLException e) {
            Log.e(TAG, "Error upgrading database from " + oldVersion + " to " + newVersion, e);
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "Database downgrade requested from " + oldVersion + " to " + newVersion);
    }

    private void createCoreTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + Constants.TABLE_CATEGORIES + " ("
                + COL_CAT_ID + " INTEGER PRIMARY KEY, "
                + COL_CAT_NAME + " TEXT NOT NULL, "
                + COL_CAT_REGION + " TEXT NOT NULL, "
                + COL_CAT_DESCRIPTION + " TEXT NOT NULL, "
                + COL_CAT_COLOR + " TEXT NOT NULL, "
                + COL_CAT_ICON_KEY + " TEXT NOT NULL DEFAULT ''"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + Constants.TABLE_FLASHCARDS + " ("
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

        db.execSQL("CREATE TABLE IF NOT EXISTS " + Constants.TABLE_PROGRESS + " ("
                + COL_PROG_ID + " INTEGER PRIMARY KEY CHECK(" + COL_PROG_ID + " = 1), "
                + COL_PROG_STREAK + " INTEGER NOT NULL DEFAULT 1, "
                + COL_PROG_QUIZZES + " INTEGER NOT NULL DEFAULT 0, "
                + COL_PROG_CORRECT + " INTEGER NOT NULL DEFAULT 0, "
                + COL_PROG_TOTAL_ANSWERS + " INTEGER NOT NULL DEFAULT 0, "
                + COL_PROG_TOTAL_POINTS + " INTEGER NOT NULL DEFAULT 0, "
                + COL_PROG_PERFECT_QUIZ + " INTEGER NOT NULL DEFAULT 0, "
                + COL_PROG_LAST_STUDY + " INTEGER NOT NULL DEFAULT 0"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + Constants.TABLE_QUIZ_HISTORY + " ("
                + COL_HIST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_HIST_CATEGORY + " TEXT NOT NULL, "
                + COL_HIST_DIFFICULTY + " TEXT NOT NULL, "
                + COL_HIST_TOTAL + " INTEGER NOT NULL, "
                + COL_HIST_CORRECT + " INTEGER NOT NULL, "
                + COL_HIST_INCORRECT + " INTEGER NOT NULL, "
                + COL_HIST_ACCURACY + " INTEGER NOT NULL, "
                + COL_HIST_COMPLETED_AT + " INTEGER NOT NULL"
                + ")");
    }

    private void createExtendedTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + Constants.TABLE_BOOKMARKS + " ("
                + COL_BM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_BM_FLASHCARD_ID + " INTEGER NOT NULL UNIQUE, "
                + COL_BM_CREATED_AT + " INTEGER NOT NULL, "
                + "FOREIGN KEY(" + COL_BM_FLASHCARD_ID + ") REFERENCES "
                + Constants.TABLE_FLASHCARDS + "(" + COL_CARD_ID + ") ON DELETE CASCADE"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + Constants.TABLE_DAILY_CHALLENGES + " ("
                + COL_DC_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_DC_DATE + " TEXT NOT NULL UNIQUE, "
                + COL_DC_CORRECT + " INTEGER NOT NULL DEFAULT 0, "
                + COL_DC_TOTAL + " INTEGER NOT NULL DEFAULT 0, "
                + COL_DC_POINTS + " INTEGER NOT NULL DEFAULT 0, "
                + COL_DC_COMPLETED_AT + " INTEGER NOT NULL"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + Constants.TABLE_ACHIEVEMENTS + " ("
                + COL_ACH_ID + " TEXT PRIMARY KEY, "
                + COL_ACH_TITLE + " TEXT NOT NULL, "
                + COL_ACH_DESCRIPTION + " TEXT NOT NULL, "
                + COL_ACH_UNLOCKED + " INTEGER NOT NULL DEFAULT 0, "
                + COL_ACH_UNLOCKED_AT + " INTEGER NOT NULL DEFAULT 0"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + Constants.TABLE_COMPLETED_LESSONS + " ("
                + COL_CL_LESSON_ID + " INTEGER PRIMARY KEY, "
                + COL_CL_COMPLETED_AT + " INTEGER NOT NULL"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + Constants.TABLE_EXPLORED_CATEGORIES + " ("
                + COL_EC_CATEGORY_ID + " INTEGER PRIMARY KEY, "
                + COL_EC_EXPLORED_AT + " INTEGER NOT NULL"
                + ")");
    }

    private void ensureColumnExists(SQLiteDatabase db, String table, String column, String definition) {
        try (Cursor cursor = db.rawQuery("PRAGMA table_info(" + table + ")", null)) {
            int nameIndex = cursor.getColumnIndex("name");
            while (cursor.moveToNext()) {
                if (nameIndex >= 0 && column.equalsIgnoreCase(cursor.getString(nameIndex))) {
                    return;
                }
            }
        }
        db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
    }

    private void backfillBookmarksFromFlashcards(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        db.execSQL("INSERT OR IGNORE INTO " + Constants.TABLE_BOOKMARKS
                + " (" + COL_BM_FLASHCARD_ID + ", " + COL_BM_CREATED_AT + ") "
                + "SELECT " + COL_CARD_ID + ", ? FROM " + Constants.TABLE_FLASHCARDS
                + " WHERE " + COL_CARD_BOOKMARKED + " = 1", new Object[]{now});
    }

    private void seedInitialData(SQLiteDatabase db) {
        for (CultureCategory category : SampleDataProvider.getInitialCategories()) {
            ContentValues cv = new ContentValues();
            cv.put(COL_CAT_ID, category.getId());
            cv.put(COL_CAT_NAME, category.getName());
            cv.put(COL_CAT_REGION, category.getRegion());
            cv.put(COL_CAT_DESCRIPTION, category.getDescription());
            cv.put(COL_CAT_COLOR, category.getAccentColorHex());
            cv.put(COL_CAT_ICON_KEY, category.getIconKey());
            db.insertWithOnConflict(Constants.TABLE_CATEGORIES, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
        }

        // Only insert sample flashcards if they do not already exist (prevents duplicates on restart/upgrade)
        if (countRows(db, "SELECT COUNT(*) FROM " + Constants.TABLE_FLASHCARDS) == 0) {
            for (Flashcard card : SampleDataProvider.getInitialFlashcards()) {
                db.insert(Constants.TABLE_FLASHCARDS, null, toFlashcardValues(card));
            }
        }

        ensureDefaultProgressRow(db);
        seedAchievementDefinitions(db);
    }

    private void ensureDefaultProgressRow(SQLiteDatabase db) {
        ContentValues progressValues = new ContentValues();
        progressValues.put(COL_PROG_ID, 1);
        progressValues.put(COL_PROG_STREAK, 1);
        progressValues.put(COL_PROG_QUIZZES, 0);
        progressValues.put(COL_PROG_CORRECT, 0);
        progressValues.put(COL_PROG_TOTAL_ANSWERS, 0);
        progressValues.put(COL_PROG_TOTAL_POINTS, 0);
        progressValues.put(COL_PROG_PERFECT_QUIZ, 0);
        progressValues.put(COL_PROG_LAST_STUDY, System.currentTimeMillis());
        db.insertWithOnConflict(Constants.TABLE_PROGRESS, null, progressValues, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private void seedAchievementDefinitions(SQLiteDatabase db) {
        insertAchievementSeed(db, AchievementManager.BADGE_FIRST_STEPS,
                "First Steps", "Complete your first quiz");
        insertAchievementSeed(db, AchievementManager.BADGE_CULTURE_EXPLORER,
                "Culture Explorer", "Explore 5 cultural categories");
        insertAchievementSeed(db, AchievementManager.BADGE_KNOWLEDGE_SEEKER,
                "Knowledge Seeker", "Study 20 flashcards");
        insertAchievementSeed(db, AchievementManager.BADGE_PERFECT_SCORE,
                "Perfect Score", "Get 100% in a quiz");
        insertAchievementSeed(db, AchievementManager.BADGE_CHALLENGE_CHAMPION,
                "Challenge Champion", "Complete 5 daily challenges");
        insertAchievementSeed(db, AchievementManager.BADGE_LEARNING_MASTER,
                "Learning Master", "Complete 50 flashcards");
    }

    private void insertAchievementSeed(SQLiteDatabase db, String id, String title, String description) {
        ContentValues cv = new ContentValues();
        cv.put(COL_ACH_ID, id);
        cv.put(COL_ACH_TITLE, title);
        cv.put(COL_ACH_DESCRIPTION, description);
        cv.put(COL_ACH_UNLOCKED, 0);
        cv.put(COL_ACH_UNLOCKED_AT, 0L);
        db.insertWithOnConflict(Constants.TABLE_ACHIEVEMENTS, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    // -------------------------------------------------------------------------
    // Reusable Generic CRUD Operations
    // -------------------------------------------------------------------------

    public long insertRecord(String table, ContentValues values) {
        try {
            SQLiteDatabase db = getWritableDatabase();
            return db.insert(table, null, values);
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "insertRecord failed for table " + table, e);
            return -1L;
        }
    }

    public long insertOrIgnoreRecord(String table, ContentValues values) {
        try {
            SQLiteDatabase db = getWritableDatabase();
            return db.insertWithOnConflict(table, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "insertOrIgnoreRecord failed for table " + table, e);
            return -1L;
        }
    }

    public long insertOrReplaceRecord(String table, ContentValues values) {
        try {
            SQLiteDatabase db = getWritableDatabase();
            return db.insertWithOnConflict(table, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "insertOrReplaceRecord failed for table " + table, e);
            return -1L;
        }
    }

    public int updateRecord(String table, ContentValues values, String whereClause, String[] whereArgs) {
        try {
            SQLiteDatabase db = getWritableDatabase();
            return db.update(table, values, whereClause, whereArgs);
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "updateRecord failed for table " + table, e);
            return 0;
        }
    }

    public int deleteRecord(String table, String whereClause, String[] whereArgs) {
        try {
            SQLiteDatabase db = getWritableDatabase();
            return db.delete(table, whereClause, whereArgs);
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "deleteRecord failed for table " + table, e);
            return 0;
        }
    }

    public boolean recordExists(String table, String whereClause, String[] whereArgs) {
        try {
            SQLiteDatabase db = getReadableDatabase();
            try (Cursor cursor = db.query(table, new String[]{"1"}, whereClause, whereArgs,
                    null, null, null, "1")) {
                return cursor.moveToFirst();
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "recordExists failed for table " + table, e);
            return false;
        }
    }

    public int countRecords(String table, String whereClause, String[] whereArgs) {
        try {
            SQLiteDatabase db = getReadableDatabase();
            String sql = "SELECT COUNT(*) FROM " + table
                    + (whereClause != null && !whereClause.isEmpty() ? " WHERE " + whereClause : "");
            try (Cursor cursor = db.rawQuery(sql, whereArgs)) {
                return cursor.moveToFirst() ? cursor.getInt(0) : 0;
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "countRecords failed for table " + table, e);
            return 0;
        }
    }

    // -------------------------------------------------------------------------
    // Categories
    // -------------------------------------------------------------------------

    public List<CultureCategory> getAllCategoriesWithStats() {
        List<CultureCategory> result = new ArrayList<>();
        String query = "SELECT c." + COL_CAT_ID + ", c." + COL_CAT_NAME + ", c." + COL_CAT_REGION
                + ", c." + COL_CAT_DESCRIPTION + ", c." + COL_CAT_COLOR + ", c." + COL_CAT_ICON_KEY
                + ", COUNT(f." + COL_CARD_ID + ") AS card_count"
                + ", SUM(CASE WHEN f." + COL_CARD_MASTERED + " = 1 THEN 1 ELSE 0 END) AS mastered_count"
                + " FROM " + Constants.TABLE_CATEGORIES + " c"
                + " LEFT JOIN " + Constants.TABLE_FLASHCARDS + " f"
                + " ON c." + COL_CAT_ID + " = f." + COL_CARD_CATEGORY_ID
                + " GROUP BY c." + COL_CAT_ID
                + " ORDER BY c." + COL_CAT_ID + " ASC";

        try {
            SQLiteDatabase db = getReadableDatabase();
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
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to query categories with stats", e);
        }
        return result;
    }

    public CultureCategory getCategoryById(long categoryId) {
        String query = "SELECT c." + COL_CAT_ID + ", c." + COL_CAT_NAME + ", c." + COL_CAT_REGION
                + ", c." + COL_CAT_DESCRIPTION + ", c." + COL_CAT_COLOR + ", c." + COL_CAT_ICON_KEY
                + ", COUNT(f." + COL_CARD_ID + ") AS card_count"
                + ", SUM(CASE WHEN f." + COL_CARD_MASTERED + " = 1 THEN 1 ELSE 0 END) AS mastered_count"
                + " FROM " + Constants.TABLE_CATEGORIES + " c"
                + " LEFT JOIN " + Constants.TABLE_FLASHCARDS + " f"
                + " ON c." + COL_CAT_ID + " = f." + COL_CARD_CATEGORY_ID
                + " WHERE c." + COL_CAT_ID + " = ?"
                + " GROUP BY c." + COL_CAT_ID;

        try {
            SQLiteDatabase db = getReadableDatabase();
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
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to query category " + categoryId, e);
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Flashcards CRUD
    // -------------------------------------------------------------------------

    public List<Flashcard> getAllFlashcards() {
        return queryFlashcards(null, null);
    }

    public List<Flashcard> getFlashcardsByCategory(long categoryId) {
        return queryFlashcards(COL_CARD_CATEGORY_ID + " = ?", new String[]{String.valueOf(categoryId)});
    }

    public Flashcard getFlashcardById(long flashcardId) {
        List<Flashcard> list = queryFlashcards(COL_CARD_ID + " = ?", new String[]{String.valueOf(flashcardId)});
        return list.isEmpty() ? null : list.get(0);
    }

    public long insertFlashcard(Flashcard card) {
        if (card == null) {
            return -1L;
        }
        try {
            SQLiteDatabase db = getWritableDatabase();
            db.beginTransaction();
            try {
                long id = db.insert(Constants.TABLE_FLASHCARDS, null, toFlashcardValues(card));
                if (id > 0 && card.isBookmarked()) {
                    ContentValues bm = new ContentValues();
                    bm.put(COL_BM_FLASHCARD_ID, id);
                    bm.put(COL_BM_CREATED_AT, System.currentTimeMillis());
                    db.insertWithOnConflict(Constants.TABLE_BOOKMARKS, null, bm, SQLiteDatabase.CONFLICT_IGNORE);
                }
                db.setTransactionSuccessful();
                return id;
            } finally {
                db.endTransaction();
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to insert flashcard", e);
            return -1L;
        }
    }

    public boolean updateFlashcard(Flashcard card) {
        if (card == null || card.getId() <= 0) {
            return false;
        }
        int rows = updateRecord(Constants.TABLE_FLASHCARDS, toFlashcardValues(card),
                COL_CARD_ID + " = ?", new String[]{String.valueOf(card.getId())});
        return rows > 0;
    }

    public boolean deleteFlashcard(long flashcardId) {
        int rows = deleteRecord(Constants.TABLE_FLASHCARDS,
                COL_CARD_ID + " = ?", new String[]{String.valueOf(flashcardId)});
        return rows > 0;
    }

    public boolean updateMastered(long flashcardId, boolean mastered) {
        try {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(COL_CARD_MASTERED, mastered ? 1 : 0);
            int rows = db.update(Constants.TABLE_FLASHCARDS, cv,
                    COL_CARD_ID + " = ?", new String[]{String.valueOf(flashcardId)});
            if (rows > 0) {
                touchLastStudy(db);
            }
            return rows > 0;
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to update mastered state for card " + flashcardId, e);
            return false;
        }
    }

    public boolean markFlashcardViewed(long flashcardId) {
        try {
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
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to mark flashcard viewed " + flashcardId, e);
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Bookmarks CRUD
    // -------------------------------------------------------------------------

    public List<Flashcard> getBookmarkedFlashcards() {
        List<Flashcard> cards = new ArrayList<>();
        String query = "SELECT f.* FROM " + Constants.TABLE_FLASHCARDS + " f "
                + "INNER JOIN " + Constants.TABLE_BOOKMARKS + " b "
                + "ON f." + COL_CARD_ID + " = b." + COL_BM_FLASHCARD_ID + " "
                + "ORDER BY b." + COL_BM_CREATED_AT + " DESC, f." + COL_CARD_ID + " ASC";
        try {
            SQLiteDatabase db = getReadableDatabase();
            try (Cursor cursor = db.rawQuery(query, null)) {
                while (cursor.moveToNext()) {
                    cards.add(fromCursor(cursor));
                }
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to query bookmarked flashcards", e);
        }
        return cards;
    }

    public boolean isBookmarked(long flashcardId) {
        return recordExists(Constants.TABLE_BOOKMARKS,
                COL_BM_FLASHCARD_ID + " = ?", new String[]{String.valueOf(flashcardId)});
    }

    public int getBookmarkCount() {
        return countRecords(Constants.TABLE_BOOKMARKS, null, null);
    }

    public boolean updateBookmarked(long flashcardId, boolean bookmarked) {
        try {
            SQLiteDatabase db = getWritableDatabase();
            db.beginTransaction();
            try {
                ContentValues cv = new ContentValues();
                cv.put(COL_CARD_BOOKMARKED, bookmarked ? 1 : 0);
                int rows = db.update(Constants.TABLE_FLASHCARDS, cv,
                        COL_CARD_ID + " = ?", new String[]{String.valueOf(flashcardId)});

                if (rows > 0) {
                    if (bookmarked) {
                        ContentValues bm = new ContentValues();
                        bm.put(COL_BM_FLASHCARD_ID, flashcardId);
                        bm.put(COL_BM_CREATED_AT, System.currentTimeMillis());
                        db.insertWithOnConflict(Constants.TABLE_BOOKMARKS, null, bm, SQLiteDatabase.CONFLICT_IGNORE);
                    } else {
                        db.delete(Constants.TABLE_BOOKMARKS,
                                COL_BM_FLASHCARD_ID + " = ?", new String[]{String.valueOf(flashcardId)});
                    }
                }
                db.setTransactionSuccessful();
                return rows > 0;
            } finally {
                db.endTransaction();
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to update bookmark for card " + flashcardId, e);
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Quiz Results CRUD
    // -------------------------------------------------------------------------

    public void recordQuizResult(int correctCount, int totalCount) {
        recordQuizResult("All Categories", "Any Level", correctCount, totalCount);
    }

    public long recordQuizResult(String categoryName, String difficultyLabel,
                                 int correctCount, int totalCount) {
        long now = System.currentTimeMillis();
        int incorrectCount = Math.max(0, totalCount - correctCount);
        int accuracy = totalCount > 0 ? Math.round((correctCount * 100f) / totalCount) : 0;

        try {
            SQLiteDatabase db = getWritableDatabase();
            db.beginTransaction();
            try {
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
                long id = db.insert(Constants.TABLE_QUIZ_HISTORY, null, hist);
                db.setTransactionSuccessful();
                return id;
            } finally {
                db.endTransaction();
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to record quiz result", e);
            return -1L;
        }
    }

    public List<QuizResult> getRecentQuizResults(int limit) {
        List<QuizResult> results = new ArrayList<>();
        try {
            SQLiteDatabase db = getReadableDatabase();
            try (Cursor cursor = db.query(
                    Constants.TABLE_QUIZ_HISTORY,
                    null,
                    null,
                    null,
                    null,
                    null,
                    COL_HIST_COMPLETED_AT + " DESC",
                    limit > 0 ? String.valueOf(limit) : null)) {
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
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to load quiz results", e);
        }
        return results;
    }

    // -------------------------------------------------------------------------
    // Learning Progress & Completed Activities CRUD
    // -------------------------------------------------------------------------

    public UserProgress getUserProgress() {
        UserProgress progress = new UserProgress();
        try {
            SQLiteDatabase db = getReadableDatabase();
            int totalCards = countRows(db, "SELECT COUNT(*) FROM " + Constants.TABLE_FLASHCARDS);
            int viewedCards = countRows(db, "SELECT COUNT(*) FROM " + Constants.TABLE_FLASHCARDS
                    + " WHERE " + COL_CARD_VIEWED + " = 1");
            int masteredCards = countRows(db, "SELECT COUNT(*) FROM " + Constants.TABLE_FLASHCARDS
                    + " WHERE " + COL_CARD_MASTERED + " = 1");
            int bookmarkedCards = countRows(db, "SELECT COUNT(*) FROM " + Constants.TABLE_BOOKMARKS);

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
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to load user progress", e);
        }
        return progress;
    }

    public int getTotalPoints() {
        try {
            SQLiteDatabase db = getReadableDatabase();
            try (Cursor cursor = db.rawQuery(
                    "SELECT " + COL_PROG_TOTAL_POINTS + " FROM " + Constants.TABLE_PROGRESS
                            + " WHERE " + COL_PROG_ID + " = 1", null)) {
                if (cursor.moveToFirst()) {
                    return cursor.getInt(0);
                }
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to read total points", e);
        }
        return 0;
    }

    public void addPoints(int points) {
        if (points <= 0) {
            return;
        }
        try {
            SQLiteDatabase db = getWritableDatabase();
            db.execSQL("UPDATE " + Constants.TABLE_PROGRESS + " SET "
                    + COL_PROG_TOTAL_POINTS + " = " + COL_PROG_TOTAL_POINTS + " + ? "
                    + "WHERE " + COL_PROG_ID + " = 1", new Object[]{points});
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to add points", e);
        }
    }

    public void markPerfectQuizAchieved() {
        ContentValues cv = new ContentValues();
        cv.put(COL_PROG_PERFECT_QUIZ, 1);
        updateRecord(Constants.TABLE_PROGRESS, cv, COL_PROG_ID + " = 1", null);
    }

    public boolean hasPerfectQuizAchieved() {
        try {
            SQLiteDatabase db = getReadableDatabase();
            try (Cursor cursor = db.rawQuery(
                    "SELECT " + COL_PROG_PERFECT_QUIZ + " FROM " + Constants.TABLE_PROGRESS
                            + " WHERE " + COL_PROG_ID + " = 1", null)) {
                return cursor.moveToFirst() && cursor.getInt(0) == 1;
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to check perfect quiz flag", e);
            return false;
        }
    }

    public boolean isLessonCompleted(long lessonId) {
        return recordExists(Constants.TABLE_COMPLETED_LESSONS,
                COL_CL_LESSON_ID + " = ?", new String[]{String.valueOf(lessonId)});
    }

    public void setLessonCompleted(long lessonId, boolean completed) {
        if (lessonId <= 0) {
            return;
        }
        if (completed) {
            ContentValues cv = new ContentValues();
            cv.put(COL_CL_LESSON_ID, lessonId);
            cv.put(COL_CL_COMPLETED_AT, System.currentTimeMillis());
            insertOrIgnoreRecord(Constants.TABLE_COMPLETED_LESSONS, cv);
        } else {
            deleteRecord(Constants.TABLE_COMPLETED_LESSONS,
                    COL_CL_LESSON_ID + " = ?", new String[]{String.valueOf(lessonId)});
        }
    }

    public Set<Long> getCompletedLessonIds() {
        Set<Long> ids = new HashSet<>();
        try {
            SQLiteDatabase db = getReadableDatabase();
            try (Cursor cursor = db.query(Constants.TABLE_COMPLETED_LESSONS,
                    new String[]{COL_CL_LESSON_ID}, null, null, null, null, null)) {
                while (cursor.moveToNext()) {
                    ids.add(cursor.getLong(0));
                }
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to get completed lesson IDs", e);
        }
        return ids;
    }

    public int getCompletedLessonsCount() {
        return countRecords(Constants.TABLE_COMPLETED_LESSONS, null, null);
    }

    public void markCategoryExplored(long categoryId) {
        if (categoryId <= 0) {
            return;
        }
        ContentValues cv = new ContentValues();
        cv.put(COL_EC_CATEGORY_ID, categoryId);
        cv.put(COL_EC_EXPLORED_AT, System.currentTimeMillis());
        insertOrIgnoreRecord(Constants.TABLE_EXPLORED_CATEGORIES, cv);
    }

    public int getExploredCategoriesCount() {
        return countRecords(Constants.TABLE_EXPLORED_CATEGORIES, null, null);
    }

    // -------------------------------------------------------------------------
    // Daily Challenges CRUD
    // -------------------------------------------------------------------------

    public boolean isDailyChallengeCompleted(String dateKey) {
        if (dateKey == null || dateKey.isEmpty()) {
            return false;
        }
        return recordExists(Constants.TABLE_DAILY_CHALLENGES,
                COL_DC_DATE + " = ?", new String[]{dateKey});
    }

    public int getDailyChallengePointsForDate(String dateKey) {
        if (dateKey == null || dateKey.isEmpty()) {
            return 0;
        }
        try {
            SQLiteDatabase db = getReadableDatabase();
            try (Cursor cursor = db.query(Constants.TABLE_DAILY_CHALLENGES,
                    new String[]{COL_DC_POINTS},
                    COL_DC_DATE + " = ?", new String[]{dateKey},
                    null, null, null)) {
                if (cursor.moveToFirst()) {
                    return cursor.getInt(0);
                }
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to get daily challenge points for " + dateKey, e);
        }
        return 0;
    }

    public int getChallengesCompletedCount() {
        return countRecords(Constants.TABLE_DAILY_CHALLENGES, null, null);
    }

    /**
     * Records a daily challenge completion if not already recorded for dateKey.
     * Returns true if newly recorded, false if already completed on that date.
     */
    public boolean recordDailyChallengeCompletion(String dateKey, int correctCount,
                                                  int totalQuestions, int earnedPoints) {
        if (dateKey == null || dateKey.isEmpty()) {
            return false;
        }
        int safePoints = Math.max(0, earnedPoints);
        try {
            SQLiteDatabase db = getWritableDatabase();
            db.beginTransaction();
            try {
                ContentValues cv = new ContentValues();
                cv.put(COL_DC_DATE, dateKey);
                cv.put(COL_DC_CORRECT, Math.max(0, correctCount));
                cv.put(COL_DC_TOTAL, Math.max(0, totalQuestions));
                cv.put(COL_DC_POINTS, safePoints);
                cv.put(COL_DC_COMPLETED_AT, System.currentTimeMillis());

                long insertedId = db.insertWithOnConflict(Constants.TABLE_DAILY_CHALLENGES,
                        null, cv, SQLiteDatabase.CONFLICT_IGNORE);
                if (insertedId <= 0) {
                    return false;
                }

                db.execSQL("UPDATE " + Constants.TABLE_PROGRESS + " SET "
                        + COL_PROG_TOTAL_POINTS + " = " + COL_PROG_TOTAL_POINTS + " + ?, "
                        + COL_PROG_LAST_STUDY + " = ? "
                        + "WHERE " + COL_PROG_ID + " = 1",
                        new Object[]{safePoints, System.currentTimeMillis()});

                db.setTransactionSuccessful();
                return true;
            } finally {
                db.endTransaction();
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to record daily challenge completion", e);
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Achievements CRUD
    // -------------------------------------------------------------------------

    public boolean isAchievementUnlocked(String achievementId) {
        if (achievementId == null || achievementId.isEmpty()) {
            return false;
        }
        return recordExists(Constants.TABLE_ACHIEVEMENTS,
                COL_ACH_ID + " = ? AND " + COL_ACH_UNLOCKED + " = 1",
                new String[]{achievementId});
    }

    public boolean unlockAchievement(String achievementId, String title, String description) {
        if (achievementId == null || achievementId.isEmpty()) {
            return false;
        }
        try {
            SQLiteDatabase db = getWritableDatabase();
            db.beginTransaction();
            try {
                insertAchievementSeed(db, achievementId,
                        title != null ? title : achievementId,
                        description != null ? description : "");

                ContentValues cv = new ContentValues();
                cv.put(COL_ACH_UNLOCKED, 1);
                cv.put(COL_ACH_UNLOCKED_AT, System.currentTimeMillis());
                int rows = db.update(Constants.TABLE_ACHIEVEMENTS, cv,
                        COL_ACH_ID + " = ? AND " + COL_ACH_UNLOCKED + " = 0",
                        new String[]{achievementId});
                db.setTransactionSuccessful();
                return rows > 0;
            } finally {
                db.endTransaction();
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to unlock achievement " + achievementId, e);
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Reset
    // -------------------------------------------------------------------------

    public void resetStudyProgress() {
        try {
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
                progValues.put(COL_PROG_TOTAL_POINTS, 0);
                progValues.put(COL_PROG_PERFECT_QUIZ, 0);
                progValues.put(COL_PROG_LAST_STUDY, System.currentTimeMillis());
                db.update(Constants.TABLE_PROGRESS, progValues, COL_PROG_ID + " = 1", null);

                db.delete(Constants.TABLE_BOOKMARKS, null, null);
                db.delete(Constants.TABLE_QUIZ_HISTORY, null, null);
                db.delete(Constants.TABLE_DAILY_CHALLENGES, null, null);
                db.delete(Constants.TABLE_COMPLETED_LESSONS, null, null);
                db.delete(Constants.TABLE_EXPLORED_CATEGORIES, null, null);

                ContentValues achValues = new ContentValues();
                achValues.put(COL_ACH_UNLOCKED, 0);
                achValues.put(COL_ACH_UNLOCKED_AT, 0L);
                db.update(Constants.TABLE_ACHIEVEMENTS, achValues, null, null);

                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to reset study progress", e);
        }
    }

    // -------------------------------------------------------------------------
    // Internal Helpers
    // -------------------------------------------------------------------------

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
        try {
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
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Failed to query flashcards", e);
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
