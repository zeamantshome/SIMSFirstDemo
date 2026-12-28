package com.example.sims;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button addStudentButton = findViewById(R.id.buttonAddStudent);
        Button viewStudentsButton = findViewById(R.id.buttonViewStudents);

        addStudentButton.setOnClickListener(view ->
                startActivity(new Intent(MainActivity.this, AddStudentActivity.class)));

        viewStudentsButton.setOnClickListener(view ->
                startActivity(new Intent(MainActivity.this, StudentListActivity.class)));
    }
}

