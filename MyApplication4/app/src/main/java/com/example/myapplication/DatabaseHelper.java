package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "HabitNow.db";
    private static final int DATABASE_VERSION = 1;

    // Habits table
    private static final String TABLE_HABITS = "habits";
    private static final String COLUMN_HABIT_ID = "id";
    private static final String COLUMN_HABIT_NAME = "name";
    private static final String COLUMN_HABIT_DESCRIPTION = "description";
    private static final String COLUMN_HABIT_DAYS = "days";
    private static final String COLUMN_HABIT_TIME = "time";
    private static final String COLUMN_HABIT_COLOR = "color";
    private static final String COLUMN_HABIT_COMPLETED_DAYS = "completed_days";
    private static final String COLUMN_HABIT_CREATED_DATE = "created_date";
    private static final String COLUMN_HABIT_STREAK = "streak";

    // Tasks table
    private static final String TABLE_TASKS = "tasks";
    private static final String COLUMN_TASK_ID = "id";
    private static final String COLUMN_TASK_NAME = "name";
    private static final String COLUMN_TASK_DESCRIPTION = "description";
    private static final String COLUMN_TASK_DATE = "date";
    private static final String COLUMN_TASK_TIME = "time";
    private static final String COLUMN_TASK_PRIORITY = "priority";
    private static final String COLUMN_TASK_COMPLETED = "completed";
    private static final String COLUMN_TASK_CREATED_DATE = "created_date";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createHabitsTable = "CREATE TABLE " + TABLE_HABITS + "("
                + COLUMN_HABIT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_HABIT_NAME + " TEXT,"
                + COLUMN_HABIT_DESCRIPTION + " TEXT,"
                + COLUMN_HABIT_DAYS + " TEXT,"
                + COLUMN_HABIT_TIME + " TEXT,"
                + COLUMN_HABIT_COLOR + " INTEGER,"
                + COLUMN_HABIT_COMPLETED_DAYS + " TEXT,"
                + COLUMN_HABIT_CREATED_DATE + " INTEGER,"
                + COLUMN_HABIT_STREAK + " INTEGER"
                + ")";
        db.execSQL(createHabitsTable);

        String createTasksTable = "CREATE TABLE " + TABLE_TASKS + "("
                + COLUMN_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TASK_NAME + " TEXT,"
                + COLUMN_TASK_DESCRIPTION + " TEXT,"
                + COLUMN_TASK_DATE + " TEXT,"
                + COLUMN_TASK_TIME + " TEXT,"
                + COLUMN_TASK_PRIORITY + " INTEGER,"
                + COLUMN_TASK_COMPLETED + " INTEGER,"
                + COLUMN_TASK_CREATED_DATE + " INTEGER"
                + ")";
        db.execSQL(createTasksTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HABITS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }

    // Habit CRUD operations
    public long addHabit(Habit habit) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HABIT_NAME, habit.getName());
        values.put(COLUMN_HABIT_DESCRIPTION, habit.getDescription());
        values.put(COLUMN_HABIT_DAYS, arrayToString(habit.getDays()));
        values.put(COLUMN_HABIT_TIME, habit.getTime());
        values.put(COLUMN_HABIT_COLOR, habit.getColor());
        values.put(COLUMN_HABIT_COMPLETED_DAYS, arrayToString(habit.getCompletedDays()));
        values.put(COLUMN_HABIT_CREATED_DATE, habit.getCreatedDate());
        values.put(COLUMN_HABIT_STREAK, habit.getStreak());

        long id = db.insert(TABLE_HABITS, null, values);
        db.close();
        return id;
    }

    public List<Habit> getAllHabits() {
        List<Habit> habits = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_HABITS + " ORDER BY " + COLUMN_HABIT_CREATED_DATE + " DESC";

        try (SQLiteDatabase db = this.getWritableDatabase();
             Cursor cursor = db.rawQuery(selectQuery, null)) {

            if (cursor != null && cursor.moveToFirst()) {
                // Get column indices safely
                int idIndex = cursor.getColumnIndex(COLUMN_HABIT_ID);
                int nameIndex = cursor.getColumnIndex(COLUMN_HABIT_NAME);
                int descriptionIndex = cursor.getColumnIndex(COLUMN_HABIT_DESCRIPTION);
                int daysIndex = cursor.getColumnIndex(COLUMN_HABIT_DAYS);
                int timeIndex = cursor.getColumnIndex(COLUMN_HABIT_TIME);
                int colorIndex = cursor.getColumnIndex(COLUMN_HABIT_COLOR);
                int completedDaysIndex = cursor.getColumnIndex(COLUMN_HABIT_COMPLETED_DAYS);
                int createdDateIndex = cursor.getColumnIndex(COLUMN_HABIT_CREATED_DATE);
                int streakIndex = cursor.getColumnIndex(COLUMN_HABIT_STREAK);

                do {
                    Habit habit = new Habit();

                    // Set values with null checks
                    if (idIndex != -1) habit.setId(cursor.getInt(idIndex));
                    if (nameIndex != -1) habit.setName(cursor.getString(nameIndex));
                    if (descriptionIndex != -1) habit.setDescription(cursor.getString(descriptionIndex));
                    if (daysIndex != -1) habit.setDays(stringToArray(cursor.getString(daysIndex)));
                    if (timeIndex != -1) habit.setTime(cursor.getString(timeIndex));
                    if (colorIndex != -1) habit.setColor(cursor.getInt(colorIndex));
                    if (completedDaysIndex != -1) habit.setCompletedDays(stringToBooleanArray(cursor.getString(completedDaysIndex)));
                    if (createdDateIndex != -1) habit.setCreatedDate(cursor.getLong(createdDateIndex));
                    if (streakIndex != -1) habit.setStreak(cursor.getInt(streakIndex));

                    habits.add(habit);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting habits", e);
        }
        return habits;
    }

    public int updateHabit(Habit habit) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HABIT_NAME, habit.getName());
        values.put(COLUMN_HABIT_DESCRIPTION, habit.getDescription());
        values.put(COLUMN_HABIT_DAYS, arrayToString(habit.getDays()));
        values.put(COLUMN_HABIT_TIME, habit.getTime());
        values.put(COLUMN_HABIT_COLOR, habit.getColor());
        values.put(COLUMN_HABIT_COMPLETED_DAYS, arrayToString(habit.getCompletedDays()));
        values.put(COLUMN_HABIT_STREAK, habit.getStreak());

        return db.update(TABLE_HABITS, values, COLUMN_HABIT_ID + " = ?",
                new String[]{String.valueOf(habit.getId())});
    }

    public void deleteHabit(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_HABITS, COLUMN_HABIT_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // Task CRUD operations
    public long addTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TASK_NAME, task.getName());
        values.put(COLUMN_TASK_DESCRIPTION, task.getDescription());
        values.put(COLUMN_TASK_DATE, task.getDate());
        values.put(COLUMN_TASK_TIME, task.getTime());
        values.put(COLUMN_TASK_PRIORITY, task.getPriority());
        values.put(COLUMN_TASK_COMPLETED, task.isCompleted() ? 1 : 0);
        values.put(COLUMN_TASK_CREATED_DATE, task.getCreatedDate());

        long id = db.insert(TABLE_TASKS, null, values);
        db.close();
        return id;
    }

    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_TASKS + " ORDER BY " + COLUMN_TASK_CREATED_DATE + " DESC";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.rawQuery(selectQuery, null);

            if (cursor != null && cursor.moveToFirst()) {
                // Get column indices safely
                int idIndex = cursor.getColumnIndex(COLUMN_TASK_ID);
                int nameIndex = cursor.getColumnIndex(COLUMN_TASK_NAME);
                int descriptionIndex = cursor.getColumnIndex(COLUMN_TASK_DESCRIPTION);
                int dateIndex = cursor.getColumnIndex(COLUMN_TASK_DATE);
                int timeIndex = cursor.getColumnIndex(COLUMN_TASK_TIME);
                int priorityIndex = cursor.getColumnIndex(COLUMN_TASK_PRIORITY);
                int completedIndex = cursor.getColumnIndex(COLUMN_TASK_COMPLETED);
                int createdDateIndex = cursor.getColumnIndex(COLUMN_TASK_CREATED_DATE);

                do {
                    Task task = new Task();

                    // Use getColumnIndexOrThrow for better error handling, or check for -1
                    if (idIndex != -1) task.setId(cursor.getInt(idIndex));
                    if (nameIndex != -1) task.setName(cursor.getString(nameIndex));
                    if (descriptionIndex != -1) task.setDescription(cursor.getString(descriptionIndex));
                    if (dateIndex != -1) task.setDate(cursor.getString(dateIndex));
                    if (timeIndex != -1) task.setTime(cursor.getString(timeIndex));
                    if (priorityIndex != -1) task.setPriority(cursor.getInt(priorityIndex));
                    if (completedIndex != -1) task.setCompleted(cursor.getInt(completedIndex) == 1);
                    if (createdDateIndex != -1) task.setCreatedDate(cursor.getLong(createdDateIndex));

                    tasks.add(task);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting tasks", e);
        } finally {
            // Ensure cursor and database are closed properly
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }
        return tasks;
    }

    public int updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TASK_NAME, task.getName());
        values.put(COLUMN_TASK_DESCRIPTION, task.getDescription());
        values.put(COLUMN_TASK_DATE, task.getDate());
        values.put(COLUMN_TASK_TIME, task.getTime());
        values.put(COLUMN_TASK_PRIORITY, task.getPriority());
        values.put(COLUMN_TASK_COMPLETED, task.isCompleted() ? 1 : 0);

        return db.update(TABLE_TASKS, values, COLUMN_TASK_ID + " = ?",
                new String[]{String.valueOf(task.getId())});
    }

    public void deleteTask(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TASKS, COLUMN_TASK_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // Helper methods
    private String arrayToString(String[] array) {
        StringBuilder sb = new StringBuilder();
        for (String s : array) {
            sb.append(s).append(",");
        }
        return sb.toString();
    }

    private String[] stringToArray(String str) {
        return str.split(",");
    }

    private String arrayToString(boolean[] array) {
        StringBuilder sb = new StringBuilder();
        for (boolean b : array) {
            sb.append(b ? "1" : "0").append(",");
        }
        return sb.toString();
    }

    private boolean[] stringToBooleanArray(String str) {
        String[] strings = str.split(",");
        boolean[] booleans = new boolean[strings.length];
        for (int i = 0; i < strings.length; i++) {
            booleans[i] = strings[i].equals("1");
        }
        return booleans;
    }
}
