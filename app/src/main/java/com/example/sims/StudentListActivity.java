
package com.example.sims;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StudentListActivity extends Activity {

    private DatabaseHelper databaseHelper;
    private StudentListAdapter adapter;
    private EditText searchInput;
    private TextView emptyView;

    private List<Student> allStudents = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        databaseHelper = new DatabaseHelper(this);

        searchInput = findViewById(R.id.editSearchStudents);

        ListView studentListView = findViewById(R.id.listStudents);

        emptyView = findViewById(R.id.textEmptyStudents);

        Button addStudentButton =
                findViewById(R.id.buttonAddFromList);

        Button homeButton =
                findViewById(R.id.buttonHomeFromList);

        adapter = new StudentListAdapter(
                this,
                new ArrayList<>()
        );

        studentListView.setAdapter(adapter);
        studentListView.setEmptyView(emptyView);

        // Show Edit and Delete options when a student is selected
        studentListView.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Student selectedStudent =
                            adapter.getItem(position);

                    if (selectedStudent != null) {
                        showStudentOptions(selectedStudent);
                    }
                }
        );

        addStudentButton.setOnClickListener(view ->
                startActivity(
                        new Intent(this, AddStudentActivity.class)
                )
        );

        homeButton.setOnClickListener(view -> finish());

        // Search students while typing
        searchInput.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                filterStudents(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    // Load students whenever this screen becomes active
    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }

    private void loadStudents() {

        allStudents = databaseHelper.getAllStudents();

        filterStudents(searchInput.getText().toString());
    }

    // Filter students by ID, name, department or phone
    private void filterStudents(String query) {

        String normalizedQuery =
                query.toLowerCase(Locale.ROOT).trim();

        List<Student> filteredStudents = new ArrayList<>();

        for (Student student : allStudents) {

            String searchable = (
                    student.getStudentId() + " " +
                            student.getFullName() + " " +
                            student.getDepartment() + " " +
                            student.getPhoneNumber()
            ).toLowerCase(Locale.ROOT);

            if (searchable.contains(normalizedQuery)) {
                filteredStudents.add(student);
            }
        }

        adapter.replaceStudents(filteredStudents);

        emptyView.setText(
                normalizedQuery.isEmpty()
                        ? R.string.no_students
                        : R.string.no_search_results
        );
    }

    // Display the available actions for a selected student
    private void showStudentOptions(Student student) {

        String studentName = student.getFullName();

        if (studentName == null || studentName.trim().isEmpty()) {
            studentName = "Student";
        }

        new AlertDialog.Builder(this)
                .setTitle(studentName)
                .setItems(
                        new String[]{
                                "Edit Student",
                                "Delete Student"
                        },
                        (dialog, which) -> {

                            if (which == 0) {
                                openEditStudent(student);
                            } else if (which == 1) {
                                confirmDeleteStudent(student);
                            }
                        }
                )
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Open the existing registration form in edit mode
    private void openEditStudent(Student student) {

        Intent intent = new Intent(
                this,
                AddStudentActivity.class
        );

        intent.putExtra(
                AddStudentActivity.EXTRA_STUDENT_DATABASE_ID,
                student.getDatabaseId()
        );

        startActivity(intent);
    }

    // Ask for confirmation before deleting a student
    private void confirmDeleteStudent(Student student) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage(
                        "Are you sure you want to delete " +
                                student.getFullName() + "?"
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted = databaseHelper.deleteStudent(
                            student.getDatabaseId()
                    );

                    if (deleted) {

                        Toast.makeText(
                                this,
                                "Student deleted successfully.",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadStudents();

                    } else {

                        Toast.makeText(
                                this,
                                "Could not delete student.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .show();
    }

    @Override
    protected void onDestroy() {

        if (databaseHelper != null) {
            databaseHelper.close();
        }

        super.onDestroy();
    }
}
