
package com.example.sims;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class EnterGradeActivity extends Activity {

    private Spinner studentSpinner;
    private EditText subjectInput;
    private EditText scoreInput;
    private EditText maximumScoreInput;

    private DatabaseHelper databaseHelper;
    private List<Student> students;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enter_grade);

        databaseHelper = new DatabaseHelper(this);

        studentSpinner = findViewById(R.id.spinnerGradeStudent);
        subjectInput = findViewById(R.id.editGradeSubject);
        scoreInput = findViewById(R.id.editGradeScore);
        maximumScoreInput = findViewById(R.id.editMaximumScore);

        Button saveButton = findViewById(R.id.buttonSaveGrade);
        Button backButton = findViewById(R.id.buttonBackGrade);

        loadStudents();

        saveButton.setOnClickListener(v -> saveGrade());

        backButton.setOnClickListener(v -> finish());
    }

    private void loadStudents() {

        students = databaseHelper.getAllStudents();

        if (students.isEmpty()) {

            Toast.makeText(
                    this,
                    "No registered students found.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        List<String> studentNames = new ArrayList<>();

        for (Student student : students) {

            studentNames.add(
                    student.getStudentId()
                            + " - "
                            + student.getFullName()
            );
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                studentNames
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        studentSpinner.setAdapter(adapter);
    }

    private void saveGrade() {

        if (students == null || students.isEmpty()) {
            return;
        }

        String subject =
                subjectInput.getText().toString().trim();

        String scoreText =
                scoreInput.getText().toString().trim();

        String maximumText =
                maximumScoreInput.getText().toString().trim();

        if (subject.isEmpty()) {

            subjectInput.setError("Enter a subject.");
            subjectInput.requestFocus();
            return;
        }

        if (scoreText.isEmpty()) {

            scoreInput.setError("Enter the score.");
            scoreInput.requestFocus();
            return;
        }

        if (maximumText.isEmpty()) {

            maximumScoreInput.setError("Enter the maximum score.");
            maximumScoreInput.requestFocus();
            return;
        }

        double score;
        double maximumScore;

        try {

            score = Double.parseDouble(scoreText);
            maximumScore = Double.parseDouble(maximumText);

        } catch (NumberFormatException e) {

            Toast.makeText(
                    this,
                    "Enter valid numeric scores.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (!Double.isFinite(score)
                || !Double.isFinite(maximumScore)
                || maximumScore <= 0
                || score < 0
                || score > maximumScore) {

            Toast.makeText(
                    this,
                    "Score must be between zero and the maximum score.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        Student selectedStudent =
                students.get(studentSpinner.getSelectedItemPosition());

        boolean saved = databaseHelper.insertGrade(
                selectedStudent.getDatabaseId(),
                subject,
                score,
                maximumScore
        );

        if (saved) {

            Toast.makeText(
                    this,
                    "Grade saved successfully as DRAFT.",
                    Toast.LENGTH_LONG
            ).show();

            subjectInput.setText("");
            scoreInput.setText("");
            maximumScoreInput.setText("");

        } else {

            Toast.makeText(
                    this,
                    "Could not save grade. Please try again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    @Override
    protected void onDestroy() {

        if (databaseHelper != null) {
            databaseHelper.close();
        }

        super.onDestroy();
    }
}
