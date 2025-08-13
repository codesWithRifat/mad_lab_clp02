package com.example.lab9;

import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

public class EnrollmentDisplayActivity extends AppCompatActivity {

    TextView tvEnrollmentTable;
    SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enrollment_display);

        tvEnrollmentTable = findViewById(R.id.tvEnrollmentTable);

        db = openOrCreateDatabase("CollegeDB", MODE_PRIVATE, null);

        displayEnrollments();
    }

    private void displayEnrollments() {
        try {
            Cursor c = db.rawQuery(
                    "SELECT enrollment_id, student_id, course_id, grade FROM Enrollments", null);

            if (c.getCount() == 0) {
                tvEnrollmentTable.setText("No enrollments found.");
                return;
            }

            StringBuilder tableData = new StringBuilder();

            // Table header
            tableData.append(String.format("%-3s | %-10s | %-10s | %-5s\n",
                    "ID", "StudentID", "CourseID", "Grade"));
            tableData.append("------------------------------------\n");

            // Table rows
            while (c.moveToNext()) {
                int id = c.getInt(0);
                int studentId = c.getInt(1);
                int courseId = c.getInt(2);
                String grade = c.getString(3);

                tableData.append(String.format("%-3d | %-10d | %-10d | %-5s\n",
                        id, studentId, courseId, grade));
            }

            tvEnrollmentTable.setText(tableData.toString());
            c.close();
        } catch (Exception e) {
            Toast.makeText(this, "Error displaying enrollments: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null && db.isOpen()) db.close();
    }
}
