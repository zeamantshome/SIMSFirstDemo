package com.example.sims;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "sims.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_STUDENTS = "students";
    private static final String COLUMN_ROW_ID = "_id";
    private static final String COLUMN_STUDENT_ID = "student_id";
    private static final String COLUMN_FULL_NAME = "full_name";
    private static final String COLUMN_DEPARTMENT = "department";
    private static final String COLUMN_PHONE = "phone_number";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_STUDENTS + " ("
                + COLUMN_ROW_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_STUDENT_ID + " TEXT, "
                + COLUMN_FULL_NAME + " TEXT, "
                + COLUMN_DEPARTMENT + " TEXT, "
                + COLUMN_PHONE + " TEXT"
                + ")";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // No schema upgrades are needed for this first demo.
    }

    public boolean insertStudent(String studentId, String fullName, String department, String phoneNumber) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STUDENT_ID, studentId);
        values.put(COLUMN_FULL_NAME, fullName);
        values.put(COLUMN_DEPARTMENT, department);
        values.put(COLUMN_PHONE, phoneNumber);
        return db.insert(TABLE_STUDENTS, null, values) != -1;
    }

    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_STUDENTS,
                new String[]{COLUMN_ROW_ID, COLUMN_STUDENT_ID, COLUMN_FULL_NAME, COLUMN_DEPARTMENT, COLUMN_PHONE},
                null,
                null,
                null,
                null,
                COLUMN_ROW_ID + " DESC"
        );

        try {
            while (cursor.moveToNext()) {
                students.add(new Student(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ROW_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STUDENT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEPARTMENT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE))
                ));
            }
        } finally {
            cursor.close();
        }
        return students;
    }

    // Update an existing student
    public boolean updateStudent(
            long databaseId,
            String studentId,
            String fullName,
            String department,
            String phoneNumber) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_STUDENT_ID, studentId);
        values.put(COLUMN_FULL_NAME, fullName);
        values.put(COLUMN_DEPARTMENT, department);
        values.put(COLUMN_PHONE, phoneNumber);

        int rowsUpdated = db.update(
                TABLE_STUDENTS,
                values,
                COLUMN_ROW_ID + "=?",
                new String[]{String.valueOf(databaseId)}
        );

        return rowsUpdated > 0;
    }

    // Delete an existing student
    public boolean deleteStudent(long databaseId) {

        SQLiteDatabase db = getWritableDatabase();

        int rowsDeleted = db.delete(
                TABLE_STUDENTS,
                COLUMN_ROW_ID + "=?",
                new String[]{String.valueOf(databaseId)}
        );

        return rowsDeleted > 0;
    }

    // Get one student using the database ID
    public Student getStudentById(long databaseId) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_STUDENTS,
                new String[]{
                        COLUMN_ROW_ID,
                        COLUMN_STUDENT_ID,
                        COLUMN_FULL_NAME,
                        COLUMN_DEPARTMENT,
                        COLUMN_PHONE
                },
                COLUMN_ROW_ID + "=?",
                new String[]{String.valueOf(databaseId)},
                null,
                null,
                null
        );

        try {
            if (cursor.moveToFirst()) {

                return new Student(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ROW_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STUDENT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEPARTMENT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE))
                );
            }

            return null;

        } finally {
            cursor.close();
        }
    }


    // Check whether a Student ID is already registered.
    // The excluded ID allows a student to keep their own ID when editing.
    public boolean isStudentIdTaken(
            String studentId,
            long excludedDatabaseId) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT 1 FROM " + TABLE_STUDENTS
                        + " WHERE LOWER(TRIM(" + COLUMN_STUDENT_ID
                        + ")) = LOWER(TRIM(?))"
                        + " AND " + COLUMN_ROW_ID + " != ? LIMIT 1",
                new String[]{
                        studentId.trim(),
                        String.valueOf(excludedDatabaseId)
                }
        );

        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

}

