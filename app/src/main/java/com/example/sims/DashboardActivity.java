package com.example.sims;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class DashboardActivity extends Activity {

    public static final String EXTRA_ROLE = "user_role";

    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_TEACHER = "TEACHER";
    public static final String ROLE_REGISTRAR = "DEPUTY_REGISTRAR";

    private Button actionOne;
    private Button actionTwo;
    private Button actionThree;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        TextView title = findViewById(R.id.textDashboardTitle);
        TextView subtitle = findViewById(R.id.textDashboardSubtitle);

        actionOne = findViewById(R.id.buttonDashboardOne);
        actionTwo = findViewById(R.id.buttonDashboardTwo);
        actionThree = findViewById(R.id.buttonDashboardThree);

        Button logoutButton = findViewById(R.id.buttonDashboardLogout);

        String role = getIntent().getStringExtra(EXTRA_ROLE);

        if (role == null) {
            Toast.makeText(this, "User role is missing.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        switch (role) {

            case ROLE_STUDENT:

                title.setText("Student Dashboard");
                subtitle.setText("View your academic information.");

                actionOne.setText("My Profile");
                actionTwo.setText("My Attendance");
                actionThree.setText("My Grades");

                actionOne.setOnClickListener(v ->
                        showMessage("Student profile module is upcoming."));

                actionTwo.setOnClickListener(v ->
                        showMessage("Attendance history is upcoming."));

                actionThree.setOnClickListener(v ->
                        showMessage("Grade records are upcoming."));

                break;

            case ROLE_TEACHER:

                title.setText("Teacher Dashboard");
                subtitle.setText("Manage your academic activities.");

                actionOne.setText("Attendance Management");
                actionTwo.setText("Enter Grades");
                actionThree.setText("Grade Records");

                actionOne.setOnClickListener(v ->
                        showMessage("Attendance management is upcoming."));

                actionTwo.setOnClickListener(v ->
                        startActivity(new Intent(
                                this,
                                EnterGradeActivity.class
                        )));

                actionThree.setOnClickListener(v ->
                        startActivity(new Intent(
                                this,
                                GradeRecordsActivity.class
                        )));

                break;

            case ROLE_REGISTRAR:

                title.setText("Deputy Registrar Dashboard");
                subtitle.setText("Manage student information.");

                actionOne.setText("Register Student");
                actionTwo.setText("Manage Student Records");
                actionThree.setText("View Students");

                actionOne.setOnClickListener(v ->
                        startActivity(new Intent(
                                this, AddStudentActivity.class)));

                actionTwo.setOnClickListener(v ->
                        startActivity(new Intent(
                                this, MainActivity.class)));

                actionThree.setOnClickListener(v ->
                        startActivity(new Intent(
                                this, StudentListActivity.class)));

                break;

            default:

                Toast.makeText(this, "Unknown user role.",
                        Toast.LENGTH_SHORT).show();

                finish();
                return;
        }

        logoutButton.setOnClickListener(v -> finish());
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
