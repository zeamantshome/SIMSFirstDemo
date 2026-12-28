package com.example.sims;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class AddStudentActivity extends Activity {
    private EditText studentIdInput;
    private EditText fullNameInput;
    private EditText departmentInput;
    private EditText phoneInput;
    private DatabaseHelper databaseHelper;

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

        saveButton.setOnClickListener(view -> saveStudent());
        cancelButton.setOnClickListener(view -> finish());
    }

    private void saveStudent() {
        // This first demo intentionally leaves input validation for a later project phase.
        boolean saved = databaseHelper.insertStudent(
                studentIdInput.getText().toString().trim(),
                fullNameInput.getText().toString().trim(),
                departmentInput.getText().toString().trim(),
                phoneInput.getText().toString().trim()
        );

        if (saved) {
            Toast.makeText(this, R.string.student_saved, Toast.LENGTH_SHORT).show();
            Intent listIntent = new Intent(this, StudentListActivity.class);
            listIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(listIntent);
            finish();
        } else {
            Toast.makeText(this, R.string.student_save_failed, Toast.LENGTH_SHORT).show();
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

