
package com.example.sims;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GradeRecordsActivity extends Activity {

    private DatabaseHelper databaseHelper;
    private ArrayAdapter<String> adapter;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grade_records);

        databaseHelper = new DatabaseHelper(this);

        ListView gradeList = findViewById(R.id.listGradeRecords);
        emptyView = findViewById(R.id.textEmptyGrades);

        Button backButton = findViewById(R.id.buttonBackGradeRecords);

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                new ArrayList<>()
        );

        gradeList.setAdapter(adapter);
        gradeList.setEmptyView(emptyView);

        backButton.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGradeRecords();
    }

    private void loadGradeRecords() {

        List<Grade> grades = databaseHelper.getAllGrades();

        List<String> displayRecords = new ArrayList<>();

        for (Grade grade : grades) {

            String record =
                    "Student: " + grade.getStudentName()
                            + "\nStudent ID: " + grade.getStudentId()
                            + "\nSubject: " + grade.getSubject()
                            + "\nScore: "
                            + String.format(
                            Locale.ROOT,
                            "%.2f / %.2f",
                            grade.getScore(),
                            grade.getMaximumScore()
                    )
                            + "\nStatus: " + grade.getStatus();

            displayRecords.add(record);
        }

        adapter.clear();
        adapter.addAll(displayRecords);
        adapter.notifyDataSetChanged();

        emptyView.setText("No grade records found.");
    }

    @Override
    protected void onDestroy() {

        if (databaseHelper != null) {
            databaseHelper.close();
        }

        super.onDestroy();
    }
}
