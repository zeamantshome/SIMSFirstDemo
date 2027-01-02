package com.example.sims;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import android.database.sqlite.SQLiteConstraintException;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "sims.db";
    private static final int DATABASE_VERSION = 2;

    private static final String TABLE_STUDENTS = "students";

    // Grade table
    private static final String TABLE_GRADES = "grades";

    private static final String COLUMN_GRADE_ROW_ID = "_id";
    private static final String COLUMN_GRADE_STUDENT_ID =
            "student_database_id";
    private static final String COLUMN_GRADE_SUBJECT = "subject";
    private static final String COLUMN_GRADE_SCORE = "score";
    private static final String COLUMN_GRADE_MAX_SCORE = "maximum_score";
    private static final String COLUMN_GRADE_STATUS = "status";
    private static final String COLUMN_GRADE_CREATED_AT = "created_at";


    private static final String COLUMN_ROW_ID = "_id";
    private static final String COLUMN_STUDENT_ID = "student_id";
    private static final String COLUMN_FULL_NAME = "full_name";
    private static final String COLUMN_DEPARTMENT = "department";
    private static final String COLUMN_PHONE = "phone_number";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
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
        createGradesTable(db);
    }


    private void createGradesTable(SQLiteDatabase db) {

        String createGradesTable = "CREATE TABLE IF NOT EXISTS "
                + TABLE_GRADES + " ("

                + COLUMN_GRADE_ROW_ID
                + " INTEGER PRIMARY KEY AUTOINCREMENT, "

                + COLUMN_GRADE_STUDENT_ID
                + " INTEGER NOT NULL, "

                + COLUMN_GRADE_SUBJECT
                + " TEXT NOT NULL, "

                + COLUMN_GRADE_SCORE
                + " REAL NOT NULL CHECK("
                + COLUMN_GRADE_SCORE + " >= 0), "

                + COLUMN_GRADE_MAX_SCORE
                + " REAL NOT NULL CHECK("
                + COLUMN_GRADE_MAX_SCORE + " > 0 AND "
                + COLUMN_GRADE_SCORE + " <= "
                + COLUMN_GRADE_MAX_SCORE + "), "

                + COLUMN_GRADE_STATUS
                + " TEXT NOT NULL DEFAULT 'DRAFT' "
                + "CHECK(" + COLUMN_GRADE_STATUS
                + " IN ('DRAFT', 'SUBMITTED', 'PUBLISHED')), "

                + COLUMN_GRADE_CREATED_AT
                + " TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, "

                + "FOREIGN KEY("
                + COLUMN_GRADE_STUDENT_ID
                + ") REFERENCES " + TABLE_STUDENTS
                + "(" + COLUMN_ROW_ID + ") ON DELETE RESTRICT"
                + ")";

        db.execSQL(createGradesTable);
    }


    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            createGradesTable(db);
        }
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

        try {

            int rowsDeleted = db.delete(
                    TABLE_STUDENTS,
                    COLUMN_ROW_ID + "=?",
                    new String[]{String.valueOf(databaseId)}
            );

            return rowsDeleted > 0;

        } catch (SQLiteConstraintException e) {

            // A student with linked academic records cannot be deleted.
            return false;
        }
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


    public boolean insertGrade(
            long studentDatabaseId,
            String subject,
            double score,
            double maximumScore) {

        // Validate grade information
        if (studentDatabaseId <= 0
                || subject == null
                || subject.trim().isEmpty()
                || Double.isNaN(score)
                || Double.isInfinite(score)
                || Double.isNaN(maximumScore)
                || Double.isInfinite(maximumScore)
                || score < 0
                || maximumScore <= 0
                || score > maximumScore) {

            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COLUMN_GRADE_STUDENT_ID, studentDatabaseId);
        values.put(COLUMN_GRADE_SUBJECT, subject.trim());
        values.put(COLUMN_GRADE_SCORE, score);
        values.put(COLUMN_GRADE_MAX_SCORE, maximumScore);
        values.put(COLUMN_GRADE_STATUS, "DRAFT");

        try {

            long result = db.insert(TABLE_GRADES, null, values);

            return result != -1;

        } catch (SQLiteConstraintException e) {

            return false;
        }
    }


    public List<Grade> getAllGrades() {

        List<Grade> grades = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        String query =
                "SELECT g._id AS grade_id, "
                        + "g.student_database_id AS student_database_id, "
                        + "s.student_id AS student_id, "
                        + "s.full_name AS student_name, "
                        + "g.subject AS subject, "
                        + "g.score AS score, "
                        + "g.maximum_score AS maximum_score, "
                        + "g.status AS status "
                        + "FROM grades g "
                        + "INNER JOIN students s "
                        + "ON g.student_database_id = s._id "
                        + "ORDER BY g.created_at DESC, g._id DESC";

        Cursor cursor = db.rawQuery(query, null);

        try {

            while (cursor.moveToNext()) {

                grades.add(new Grade(
                        cursor.getLong(cursor.getColumnIndexOrThrow("grade_id")),
                        cursor.getLong(cursor.getColumnIndexOrThrow("student_database_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("student_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("student_name")),
                        cursor.getString(cursor.getColumnIndexOrThrow("subject")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("score")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("maximum_score")),
                        cursor.getString(cursor.getColumnIndexOrThrow("status"))
                ));
            }

        } finally {
            cursor.close();
        }

        return grades;
    }


    public List<Grade> getGradesForStudent(long studentDatabaseId) {

        List<Grade> grades = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        String query =
                "SELECT g._id AS grade_id, "
                        + "g.student_database_id AS student_database_id, "
                        + "s.student_id AS student_id, "
                        + "s.full_name AS student_name, "
                        + "g.subject AS subject, "
                        + "g.score AS score, "
                        + "g.maximum_score AS maximum_score, "
                        + "g.status AS status "
                        + "FROM grades g "
                        + "INNER JOIN students s "
                        + "ON g.student_database_id = s._id "
                        + "WHERE g.student_database_id = ? "
                        + "ORDER BY g.created_at DESC, g._id DESC";

        Cursor cursor = db.rawQuery(
                query,
                new String[]{String.valueOf(studentDatabaseId)}
        );

        try {

            while (cursor.moveToNext()) {

                grades.add(new Grade(
                        cursor.getLong(cursor.getColumnIndexOrThrow("grade_id")),
                        cursor.getLong(cursor.getColumnIndexOrThrow("student_database_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("student_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("student_name")),
                        cursor.getString(cursor.getColumnIndexOrThrow("subject")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("score")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("maximum_score")),
                        cursor.getString(cursor.getColumnIndexOrThrow("status"))
                ));
            }

        } finally {
            cursor.close();
        }

        return grades;
    }


}

