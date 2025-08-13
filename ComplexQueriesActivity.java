package com.example.lab9;

import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

public class ComplexQueriesActivity extends AppCompatActivity {

    TextView tvComplexQueries;
    SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complex_queries);

        tvComplexQueries = findViewById(R.id.tvComplexQueries);
        db = openOrCreateDatabase("CollegeDB", MODE_PRIVATE, null);

        showComplexQueries();
    }

    private void showComplexQueries() {
        StringBuilder sb = new StringBuilder();

        try {
            // 5. Retrieve all student details
            sb.append("Part 3: Basic Retrieval\n");
            Cursor c = db.rawQuery("SELECT student_id, name, age, department, email FROM Students", null);
            sb.append(String.format("5.Retrived All Student Data"));
            c.close();
            sb.append("\n");

            // 6. Show only names and emails
            sb.append("6.Show only names and emails of students:\n");
            sb.append(String.format("%-20s | %-25s\n", "Name", "Email"));
            sb.append("--------------------------------------------\n");
            c = db.rawQuery("SELECT name, email FROM Students", null);
            while (c.moveToNext()) {
                sb.append(String.format("%-20s | %-25s\n", c.getString(0), c.getString(1)));
            }
            c.close();
            sb.append("\n");

            // 7. Students from Computer Science
            sb.append("7.List students from the \"Computer Science\" department:\n");
            sb.append(String.format("%-3s | %-20s | %-3s\n", "ID", "Name", "Age"));
            sb.append("-------------------------------\n");
            c = db.rawQuery("SELECT student_id, name, age FROM Students WHERE department='Computer Science'", null);
            while (c.moveToNext()) {
                sb.append(String.format("%-3d | %-20s | %-3d\n", c.getInt(0), c.getString(1), c.getInt(2)));
            }
            c.close();
            sb.append("\n");

            // 8. Age between 20 and 25
            sb.append("8. Find students whose age is between 20 and 25:\n");
            sb.append(String.format("%-3s | %-20s | %-3s\n", "ID", "Name", "Age"));
            sb.append("-------------------------------\n");
            c = db.rawQuery("SELECT student_id, name, age FROM Students WHERE age BETWEEN 20 AND 25", null);
            while (c.moveToNext()) {
                sb.append(String.format("%-3d | %-20s | %-3d\n", c.getInt(0), c.getString(1), c.getInt(2)));
            }
            c.close();
            sb.append("\n");

            // 9. Courses with credits > 3 sorted descending
            sb.append("9. Courses with credits > 3:\n");
            sb.append(String.format("%-3s | %-20s | %-7s\n", "ID", "Course", "Credits"));
            sb.append("-----------------------------------\n");
            c = db.rawQuery("SELECT course_id, course_name, credits FROM Courses WHERE credits>3 ORDER BY credits DESC", null);
            while (c.moveToNext()) {
                sb.append(String.format("%-3d | %-20s | %-7d\n", c.getInt(0), c.getString(1), c.getInt(2)));
            }
            c.close();
            sb.append("\n");

            // 10. Total students per department
            sb.append("10. Total Students per Department:\n");
            sb.append(String.format("%-15s | %-5s\n", "Department", "Total"));
            sb.append("-----------------------------\n");
            c = db.rawQuery("SELECT department, COUNT(*) FROM Students GROUP BY department", null);
            while (c.moveToNext()) {
                sb.append(String.format("%-15s | %-5d\n", c.getString(0), c.getInt(1)));
            }
            c.close();
            sb.append("\n");

            // 11. Average age per department
            sb.append("11. Average Age per Department:\n");
            sb.append(String.format("%-15s | %-5s\n", "Department", "AvgAge"));
            sb.append("-----------------------------\n");
            c = db.rawQuery("SELECT department, AVG(age) FROM Students GROUP BY department", null);
            while (c.moveToNext()) {
                sb.append(String.format("%-15s | %-5.2f\n", c.getString(0), c.getDouble(1)));
            }
            c.close();
            sb.append("\n");

            // 12. Highest and lowest course credits
            sb.append("12. Highest and Lowest Credits:\n");
            c = db.rawQuery("SELECT MAX(credits), MIN(credits) FROM Courses", null);
            if (c.moveToFirst()) {
                sb.append(String.format("Max: %d, Min: %d\n", c.getInt(0), c.getInt(1)));
            }
            c.close();
            sb.append("\n");

            // 13. Students with enrolled courses
            sb.append("13. Students with Courses:\n");
            sb.append(String.format("%-20s | %-20s\n", "Student", "Course"));
            sb.append("-------------------------------------------\n");
            c = db.rawQuery("SELECT s.name, c.course_name FROM Enrollments e " +
                    "JOIN Students s ON e.student_id = s.student_id " +
                    "JOIN Courses c ON e.course_id = c.course_id", null);
            while (c.moveToNext()) {
                sb.append(String.format("%-20s | %-20s\n", c.getString(0), c.getString(1)));
            }
            c.close();
            sb.append("\n");

            // 14. Students with grade A
            sb.append("14. Students with Grade A:\n");
            sb.append(String.format("%-20s\n", "Name"));
            sb.append("--------------------\n");
            c = db.rawQuery("SELECT DISTINCT s.name FROM Students s " +
                    "JOIN Enrollments e ON s.student_id=e.student_id WHERE grade='A'", null);
            while (c.moveToNext()) {
                sb.append(String.format("%-20s\n", c.getString(0)));
            }
            c.close();
            sb.append("\n");

            // 15. Courses with no enrollment
            sb.append("15. Courses with No Enrollment:\n");
            sb.append(String.format("%-20s\n", "Course"));
            sb.append("--------------------\n");
            c = db.rawQuery("SELECT course_name FROM Courses WHERE course_id NOT IN (SELECT course_id FROM Enrollments)", null);
            while (c.moveToNext()) {
                sb.append(String.format("%-20s\n", c.getString(0)));
            }
            c.close();
            sb.append("\n");

            // 16. Department with max students
            sb.append("16. Department with Max Students:\n");
            c = db.rawQuery("SELECT department FROM Students GROUP BY department ORDER BY COUNT(*) DESC LIMIT 1", null);
            if (c.moveToFirst()) {
                sb.append(c.getString(0)).append("\n");
            }
            c.close();
            sb.append("\n");

            // 17. Students enrolled in more than 2 courses
            sb.append("17. Students with >2 Courses:\n");
            sb.append(String.format("%-20s | %-5s\n", "Name", "Courses"));
            sb.append("----------------------------\n");
            c = db.rawQuery("SELECT s.name, COUNT(*) FROM Enrollments e " +
                    "JOIN Students s ON e.student_id=s.student_id " +
                    "GROUP BY s.student_id HAVING COUNT(*)>2", null);
            while (c.moveToNext()) {
                sb.append(String.format("%-20s | %-5d\n", c.getString(0), c.getInt(1)));
            }
            c.close();
            sb.append("\n");

            // 18. Students not enrolled in any course
            sb.append("18. Students Not Enrolled:\n");
            sb.append(String.format("%-20s\n", "Name"));
            sb.append("--------------------\n");
            c = db.rawQuery("SELECT name FROM Students WHERE student_id NOT IN (SELECT student_id FROM Enrollments)", null);
            while (c.moveToNext()) {
                sb.append(String.format("%-20s\n", c.getString(0)));
            }
            c.close();
            sb.append("\n");

            // 19. Students name starts with A and ends with n
            sb.append("19. Students Name starts 'A' ends 'n':\n");
            sb.append(String.format("%-20s\n", "Name"));
            sb.append("--------------------\n");
            c = db.rawQuery("SELECT name FROM Students WHERE name LIKE 'A%n'", null);
            while (c.moveToNext()) {
                sb.append(String.format("%-20s\n", c.getString(0)));
            }
            c.close();
            sb.append("\n");

            // 20. Top 3 students by average grade point (A=4..F=0)
            sb.append("20. Top 3 Students by Avg Grade Point:\n");
            sb.append(String.format("%-20s | %-5s\n", "Name", "AvgGP"));
            sb.append("----------------------------\n");
            c = db.rawQuery(
                    "SELECT s.name, AVG(CASE grade WHEN 'A' THEN 4 WHEN 'B' THEN 3 WHEN 'C' THEN 2 WHEN 'D' THEN 1 ELSE 0 END) as avg_gp " +
                            "FROM Enrollments e JOIN Students s ON e.student_id=s.student_id " +
                            "GROUP BY s.student_id ORDER BY avg_gp DESC LIMIT 3", null);
            while (c.moveToNext()) {
                sb.append(String.format("%-20s | %-5.2f\n", c.getString(0), c.getDouble(1)));
            }
            c.close();
            sb.append("\n");

            tvComplexQueries.setText(sb.toString());

        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null && db.isOpen()) db.close();
    }
}
