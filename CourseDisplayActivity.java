package com.example.lab9;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class CourseDisplayActivity extends AppCompatActivity {
    TextView courseTable;
    Button bback, bupdate_credits;

    SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_display);

        courseTable = findViewById(R.id.course_table);
        bback = findViewById(R.id.bback);
        bupdate_credits = findViewById(R.id.bupdate_credits);

        db = openOrCreateDatabase("CollegeDB", MODE_PRIVATE, null);

        loadCourseTable();

        bback.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(intent);
            finish();
        });

        bupdate_credits.setOnClickListener(v -> updateCourseCredits());
    }

    private void loadCourseTable() {
        StringBuilder tableData = new StringBuilder();
        Cursor cursor = db.rawQuery("SELECT * FROM Courses ORDER BY course_id", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("course_id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("course_name"));
                int credits = cursor.getInt(cursor.getColumnIndexOrThrow("credits"));

                // Format: fixed-width columns
                tableData.append(String.format("%-3d | %-20s | %-2d\n", id, name, credits));
            } while (cursor.moveToNext());
        } else {
            tableData.append("No courses found");
        }
        cursor.close();
        courseTable.setText(tableData.toString());
    }

    private void updateCourseCredits() {
        try {
            db.execSQL("UPDATE Courses SET credits = CASE WHEN credits < 6 THEN credits + 1 ELSE 6 END");
            loadCourseTable();
            Toast.makeText(this, "Course credits updated (max 6)", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error updating credits: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
