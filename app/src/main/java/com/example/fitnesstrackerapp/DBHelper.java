package com.example.fitnesstrackerapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "FitnessDB";
    private static final int DB_VERSION = 1;
    private static final String TABLE_NAME = "fitness_logs";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_NAME + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "log_date TEXT, " +
                "steps INTEGER, " +
                "calories INTEGER, " +
                "workout_type TEXT)";
        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // ✔ Insert log normally
    public boolean insertLog(String date, int steps, int calories, String workout) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("log_date", date);
        values.put("steps", steps);
        values.put("calories", calories);
        values.put("workout_type", workout);

        long result = db.insert(TABLE_NAME, null, values);
        return result != -1;
    }

    // ✔ Get log for a specific date
    public FitnessLog getLogByDate(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NAME, null, "log_date=?", new String[]{date}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int steps = cursor.getInt(cursor.getColumnIndexOrThrow("steps"));
            int calories = cursor.getInt(cursor.getColumnIndexOrThrow("calories"));
            String workout = cursor.getString(cursor.getColumnIndexOrThrow("workout_type"));
            cursor.close();
            return new FitnessLog(date, steps, calories, workout);
        }

        return null;
    }

    // ✔ Get last 7 days' logs
    public ArrayList<FitnessLog> getLast7DaysLogs() {
        ArrayList<FitnessLog> logs = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        for (int i = 6; i >= 0; i--) {
            calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_YEAR, -i);
            String date = sdf.format(calendar.getTime());

            Cursor cursor = db.query(TABLE_NAME, null, "log_date=?", new String[]{date}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int steps = cursor.getInt(cursor.getColumnIndexOrThrow("steps"));
                int calories = cursor.getInt(cursor.getColumnIndexOrThrow("calories"));
                String workout = cursor.getString(cursor.getColumnIndexOrThrow("workout_type"));
                logs.add(new FitnessLog(date, steps, calories, workout));
                cursor.close();
            } else {
                logs.add(new FitnessLog(date, 0, 0, ""));
            }
        }

        return logs;
    }

    // ✔ Get today's date in yyyy-MM-dd format
    public static String getTodayDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(Calendar.getInstance().getTime());
    }

    // ✅ INSERT or UPDATE today's log
    public void insertOrUpdateLog(FitnessLog log) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("log_date", log.getDate());
        values.put("steps", log.getSteps());
        values.put("calories", log.getCalories());
        values.put("workout_type", log.getWorkoutType());

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE log_date = ?", new String[]{log.getDate()});
        if (cursor.getCount() > 0) {
            // 🔁 Update existing
            db.update(TABLE_NAME, values, "log_date = ?", new String[]{log.getDate()});
        } else {
            // ➕ Insert new
            db.insert(TABLE_NAME, null, values);
        }
        cursor.close();
    }
}
