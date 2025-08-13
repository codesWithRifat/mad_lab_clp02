package com.example.lab9;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

public class PreviewActivity extends AppCompatActivity {
    TextView tname, tage, tdepartment, temail, tadmission_date, tstudent_id;
    Button bprev, bnext, bback, bupdate_email, bdelete_student, confirm_email_update;
    EditText new_email_input;
    LinearLayout update_email_layout;
    SQLiteDatabase db;
    Cursor cursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preview);

        initializeViews();

        db = openOrCreateDatabase("CollegeDB", MODE_PRIVATE, null);

        // Load students
        cursor = db.rawQuery("SELECT * FROM Students ORDER BY student_id", null);
        if (cursor.moveToFirst()) {
            showData(cursor);
        } else {
            Toast.makeText(this, "No students found", Toast.LENGTH_SHORT).show();
        }

        setClickListeners();
    }

    private void initializeViews() {
        tstudent_id = findViewById(R.id.tstudent_id);
        tname = findViewById(R.id.tname);
        tage = findViewById(R.id.tage);
        tdepartment = findViewById(R.id.tdepartment);
        temail = findViewById(R.id.temail);
        tadmission_date = findViewById(R.id.tadmission_date);
        bprev = findViewById(R.id.bprev);
        bnext = findViewById(R.id.bnext);
        bback = findViewById(R.id.bback);
        bupdate_email = findViewById(R.id.bupdate_email);
        bdelete_student = findViewById(R.id.bdelete_student);

        // new UI elements
        update_email_layout = findViewById(R.id.update_email_layout);
        new_email_input = findViewById(R.id.new_email_input);
        confirm_email_update = findViewById(R.id.confirm_email_update);
    }

    private void setClickListeners() {
        bback.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(intent);
            finish();
        });

        bnext.setOnClickListener(v -> {
            if (cursor.moveToNext()) {
                showData(cursor);
            } else {
                Toast.makeText(getApplicationContext(), "Last Record", Toast.LENGTH_SHORT).show();
            }
        });

        bprev.setOnClickListener(v -> {
            if (cursor.moveToPrevious()) {
                showData(cursor);
            } else {
                Toast.makeText(getApplicationContext(), "First Record", Toast.LENGTH_SHORT).show();
            }
        });

        bupdate_email.setOnClickListener(v -> {
            update_email_layout.setVisibility(View.VISIBLE);
            new_email_input.setText("");
        });

        confirm_email_update.setOnClickListener(v -> {
            String newEmail = new_email_input.getText().toString().trim();
            if (newEmail.isEmpty()) {
                Toast.makeText(this, "Please enter an email", Toast.LENGTH_SHORT).show();
                return;
            }
            updateStudentEmail(newEmail);
            update_email_layout.setVisibility(View.GONE);
        });

        bdelete_student.setOnClickListener(v -> deleteStudent());
    }

    private void showData(Cursor c) {
        tstudent_id.setText("ID: " + c.getInt(c.getColumnIndexOrThrow("student_id")));
        tname.setText(c.getString(c.getColumnIndexOrThrow("name")));
        tage.setText(String.valueOf(c.getInt(c.getColumnIndexOrThrow("age"))));
        tdepartment.setText(c.getString(c.getColumnIndexOrThrow("department")));
        temail.setText(c.getString(c.getColumnIndexOrThrow("email")));
        String admissionDate = c.getString(c.getColumnIndexOrThrow("admission_date"));
        tadmission_date.setText(admissionDate != null ? admissionDate : "Not set");
    }

    private void updateStudentEmail(String newEmail) {
        try {
            int studentId = cursor.getInt(cursor.getColumnIndexOrThrow("student_id"));

            db.execSQL("UPDATE Students SET email = ? WHERE student_id = ?",
                    new String[]{newEmail, String.valueOf(studentId)});

            // Reload cursor fresh
            cursor.close();
            cursor = db.rawQuery("SELECT * FROM Students ORDER BY student_id", null);

            // Move to the updated student
            boolean found = false;
            while (cursor.moveToNext()) {
                if (cursor.getInt(cursor.getColumnIndexOrThrow("student_id")) == studentId) {
                    found = true;
                    showData(cursor);
                    break;
                }
            }

            if (!found) {
                Toast.makeText(this, "Student not found after update", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Email updated successfully", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error updating email: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    private void deleteStudent() {
        try {
            int studentId = cursor.getInt(cursor.getColumnIndexOrThrow("student_id"));

            // Check if student has enrollments
            Cursor check = db.rawQuery("SELECT COUNT(*) FROM Enrollments WHERE student_id = ?",
                    new String[]{String.valueOf(studentId)});
            check.moveToFirst();
            int count = check.getInt(0);
            check.close();

            if (count > 0) {
                Toast.makeText(this, "Delete failed: Student has enrollments", Toast.LENGTH_LONG).show();
                return;
            }

            db.execSQL("DELETE FROM Students WHERE student_id = ?",
                    new String[]{String.valueOf(studentId)});

            cursor.requery();
            if (cursor.moveToFirst()) {
                showData(cursor);
            } else {
                Toast.makeText(this, "No more students", Toast.LENGTH_SHORT).show();
            }

            Toast.makeText(this, "Student deleted successfully", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error deleting student: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cursor != null && !cursor.isClosed()) cursor.close();
        if (db != null && db.isOpen()) db.close();
    }
}
