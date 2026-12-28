package com.example.sims;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class StudentListAdapter extends ArrayAdapter<Student> {
    private final LayoutInflater inflater;

    public StudentListAdapter(Context context, List<Student> students) {
        super(context, 0, students);
        inflater = LayoutInflater.from(context);
    }

    public void replaceStudents(List<Student> students) {
        clear();
        addAll(students);
        notifyDataSetChanged();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = inflater.inflate(R.layout.row_student, parent, false);
        }

        Student student = getItem(position);
        if (student != null) {
            TextView nameView = row.findViewById(R.id.textStudentName);
            TextView detailsView = row.findViewById(R.id.textStudentDetails);

            String name = student.getFullName().isEmpty() ? "(Name not entered)" : student.getFullName();
            String id = student.getStudentId().isEmpty() ? "(ID not entered)" : student.getStudentId();
            String department = student.getDepartment().isEmpty() ? "Department not entered" : student.getDepartment();
            String phone = student.getPhoneNumber().isEmpty() ? "Phone not entered" : student.getPhoneNumber();

            nameView.setText(name);
            detailsView.setText("ID: " + id + "\n" + department + "  •  " + phone);
        }
        return row;
    }
}

