
package com.example.sims;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class AddStudentActivity extends Activity {

    public static final String EXTRA_STUDENT_DATABASE_ID =
            "student_database_id";

    private EditText studentIdInput;
    private EditText fullNameInput;
    private EditText departmentInput;
    private EditText phoneInput;

    private DatabaseHelper databaseHelper;

    private long editingStudentId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        databaseHelper = new DatabaseHelper(this);

        studentIdInput = findViewById(R.id.editStudentId);
        fullNameInput = findViewById(R.id.editFullName);
        departmentInput = findViewById(R.id.editDepartment);
        phoneInput = findViewById(R.id.editPhoneNumber);

        Button saveButton = findViewById(R.id.buttonSaveStudent);
        Button cancelButton = findViewById(R.id.buttonCancelAdd);

        // Check whether this screen was opened in edit mode
        editingStudentId = getIntent().getLongExtra(
                EXTRA_STUDENT_DATABASE_ID, -1
        );

        if (editingStudentId != -1) {
            loadStudentForEditing(saveButton);
        }

        saveButton.setOnClickListener(view -> saveStudent());

        cancelButton.setOnClickListener(view -> finish());
    }

    private void loadStudentForEditing(Button saveButton) {

        Student student =
                databaseHelper.getStudentById(editingStudentId);

        if (student == null) {
            Toast.makeText(
                    this,
                    "Student record not found.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        // Populate the form with existing student information
        studentIdInput.setText(student.getStudentId());
        fullNameInput.setText(student.getFullName());
        departmentInput.setText(student.getDepartment());
        phoneInput.setText(student.getPhoneNumber());

        saveButton.setText("Update Student");
    }

    private void saveStudent() {

        String studentId =
                studentIdInput.getText().toString().trim();

        String fullName =
                fullNameInput.getText().toString().trim();

        String department =
                departmentInput.getText().toString().trim();

        String phoneNumber =
                phoneInput.getText().toString().trim();

        // Basic required-field validation
        if (studentId.isEmpty() || fullName.isEmpty()
                || department.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please complete the required fields.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }


// Check whether this Student ID already exists
        boolean idAlreadyExists = databaseHelper.isStudentIdTaken(
                studentId,
                editingStudentId
        );

        if (idAlreadyExists) {

            studentIdInput.setError("Student ID already exists.");

            studentIdInput.requestFocus();

            Toast.makeText(
                    this,
                    "This Student ID is already registered.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }


        boolean saved;

        if (editingStudentId != -1) {

            // Update the existing student
            saved = databaseHelper.updateStudent(
                    editingStudentId,
                    studentId,
                    fullName,
                    department,
                    phoneNumber
            );

        } else {

            // Register a new student
            saved = databaseHelper.insertStudent(
                    studentId,
                    fullName,
                    department,
                    phoneNumber
            );
        }

        if (saved) {

            if (editingStudentId != -1) {

                Toast.makeText(
                        this,
                        "Student updated successfully.",
                        Toast.LENGTH_SHORT
                ).show();

                // Return to the student list
                finish();

            } else {

                Toast.makeText(
                        this,
                        "Student saved successfully.",
                        Toast.LENGTH_SHORT
                ).show();

                Intent listIntent = new Intent(
                        this,
                        StudentListActivity.class
                );

                listIntent.addFlags(
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
                                | Intent.FLAG_ACTIVITY_SINGLE_TOP
                );

                startActivity(listIntent);
                finish();
            }

        } else {

            Toast.makeText(
                    this,
                    "Student could not be saved.",
                    Toast.LENGTH_SHORT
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
