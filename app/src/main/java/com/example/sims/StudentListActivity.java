package com.example.sims;

import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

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
        Button addStudentButton = findViewById(R.id.buttonAddFromList);
        Button homeButton = findViewById(R.id.buttonHomeFromList);

        adapter = new StudentListAdapter(this, new ArrayList<>());
        studentListView.setAdapter(adapter);
        studentListView.setEmptyView(emptyView);

        addStudentButton.setOnClickListener(view ->
                startActivity(new android.content.Intent(this, AddStudentActivity.class)));
        homeButton.setOnClickListener(view -> finish());

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterStudents(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }

    private void loadStudents() {
        allStudents = databaseHelper.getAllStudents();
        filterStudents(searchInput.getText().toString());
    }

    private void filterStudents(String query) {
        String normalizedQuery = query.toLowerCase(Locale.ROOT).trim();
        List<Student> filteredStudents = new ArrayList<>();

        for (Student student : allStudents) {
            String searchable = (student.getStudentId() + " "
                    + student.getFullName() + " "
                    + student.getDepartment() + " "
                    + student.getPhoneNumber()).toLowerCase(Locale.ROOT);
            if (searchable.contains(normalizedQuery)) {
                filteredStudents.add(student);
            }
        }
        adapter.replaceStudents(filteredStudents);
        emptyView.setText(normalizedQuery.isEmpty()
                ? R.string.no_students
                : R.string.no_search_results);
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }
        super.onDestroy();
    }
}

