
package com.example.sims;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

public class LoginActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Button schoolLoginButton =
                findViewById(R.id.buttonSchoolLogin);

        LinearLayout developerPreview =
                findViewById(R.id.developerPreview);

        Button studentButton =
                findViewById(R.id.buttonPreviewStudent);

        Button teacherButton =
                findViewById(R.id.buttonPreviewTeacher);

        Button registrarButton =
                findViewById(R.id.buttonPreviewRegistrar);

        // Show role previews only in debug builds
        boolean isDebugBuild =
                (getApplicationInfo().flags
                        & ApplicationInfo.FLAG_DEBUGGABLE) != 0;

        if (isDebugBuild) {

            developerPreview.setVisibility(View.VISIBLE);

            studentButton.setOnClickListener(v ->
                    openDashboard(DashboardActivity.ROLE_STUDENT));

            teacherButton.setOnClickListener(v ->
                    openDashboard(DashboardActivity.ROLE_TEACHER));

            registrarButton.setOnClickListener(v ->
                    openDashboard(DashboardActivity.ROLE_REGISTRAR));
        }

        schoolLoginButton.setOnClickListener(view ->
                Toast.makeText(
                        this,
                        "Institutional authentication is not connected yet.",
                        Toast.LENGTH_LONG
                ).show()
        );
    }

    private void openDashboard(String role) {

        Intent intent = new Intent(
                this,
                DashboardActivity.class
        );

        intent.putExtra(
                DashboardActivity.EXTRA_ROLE,
                role
        );

        startActivity(intent);
    }
}
