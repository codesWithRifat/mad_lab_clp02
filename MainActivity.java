package com.example.lab9;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {
    EditText ename, eage, edepartment, eemail;
    EditText ecourse_name, ecredits;
    EditText estudent_id, ecourse_id, egrade;
    Button binsert_student, binsert_course, binsert_enrollment, bpopulate_data;
    Button bdisplay_students, bdisplay_courses, bcomplex_queries,bdisplay_enrollment;

    SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        initializeViews();

        // Create/Open Database
        db = openOrCreateDatabase("CollegeDB", MODE_PRIVATE, null);

        // Create all tables
        createTables();

        // Set click listeners
        setClickListeners();
    }

    private void initializeViews() {
        ename = findViewById(R.id.ename);
        eage = findViewById(R.id.eage);
        edepartment = findViewById(R.id.edepartment);
        eemail = findViewById(R.id.eemail);

        ecourse_name = findViewById(R.id.ecourse_name);
        ecredits = findViewById(R.id.ecredits);

        estudent_id = findViewById(R.id.estudent_id);
        ecourse_id = findViewById(R.id.ecourse_id);
        egrade = findViewById(R.id.egrade);

        binsert_student = findViewById(R.id.binsert_student);
        binsert_course = findViewById(R.id.binsert_course);
        binsert_enrollment = findViewById(R.id.binsert_enrollment);
        bpopulate_data = findViewById(R.id.bpopulate_data);
        bdisplay_students = findViewById(R.id.bdisplay_students);
        bdisplay_courses = findViewById(R.id.bdisplay_courses);
        bdisplay_enrollment = findViewById(R.id.bdisplay_enrollment);
        bcomplex_queries = findViewById(R.id.bcomplex_queries);
    }

    private void createTables() {
        // Create Students table
        db.execSQL("CREATE TABLE IF NOT EXISTS Students (" +
                "student_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name VARCHAR(50) NOT NULL, " +
                "age INTEGER CHECK(age > 0), " +
                "department VARCHAR(30) NOT NULL, " +
                "email VARCHAR(50) UNIQUE NOT NULL, " +
                "admission_date DATE DEFAULT CURRENT_DATE)");

        // Create Courses table
        db.execSQL("CREATE TABLE IF NOT EXISTS Courses (" +
                "course_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "course_name VARCHAR(50) NOT NULL, " +
                "credits INTEGER CHECK(credits BETWEEN 1 AND 6))");

        // Create Enrollments table
        db.execSQL("CREATE TABLE IF NOT EXISTS Enrollments (" +
                "enrollment_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "student_id INTEGER, " +
                "course_id INTEGER, " +
                "grade CHAR(1) CHECK(grade IN ('A','B','C','D','F')), " +
                "FOREIGN KEY(student_id) REFERENCES Students(student_id), " +
                "FOREIGN KEY(course_id) REFERENCES Courses(course_id))");
    }

    private void setClickListeners() {
        binsert_student.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertStudent();
            }
        });

        binsert_course.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertCourse();
            }
        });

        binsert_enrollment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertEnrollment();
            }
        });

        bpopulate_data.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                populateSampleData();
            }
        });

        bdisplay_students.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), PreviewActivity.class);
                startActivity(intent);
            }
        });

        bdisplay_courses.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), CourseDisplayActivity.class);
                startActivity(intent);
            }
        });

        bdisplay_enrollment.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), EnrollmentDisplayActivity.class);
            startActivity(intent);
        });

        bcomplex_queries.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), ComplexQueriesActivity.class);
            startActivity(intent);
        });
    }

    private void insertStudent() {
        try {
            String name = ename.getText().toString().trim();
            String ageStr = eage.getText().toString().trim();
            String dept = edepartment.getText().toString().trim();
            String email = eemail.getText().toString().trim();

            if (name.isEmpty() || ageStr.isEmpty() || dept.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int age = Integer.parseInt(ageStr);
            if (age <= 0) {
                Toast.makeText(this, "Age must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }

            db.execSQL("INSERT INTO Students (name, age, department, email) VALUES(?, ?, ?, ?)",
                    new String[]{name, String.valueOf(age), dept, email});

            Toast.makeText(this, "Student Inserted Successfully", Toast.LENGTH_SHORT).show();
            clearStudentFields();
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void insertCourse() {
        try {
            String courseName = ecourse_name.getText().toString().trim();
            String creditsStr = ecredits.getText().toString().trim();

            if (courseName.isEmpty() || creditsStr.isEmpty()) {
                Toast.makeText(this, "Please fill all course fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int credits = Integer.parseInt(creditsStr);
            if (credits < 1 || credits > 6) {
                Toast.makeText(this, "Credits must be between 1 and 6", Toast.LENGTH_SHORT).show();
                return;
            }

            db.execSQL("INSERT INTO Courses (course_name, credits) VALUES(?, ?)",
                    new String[]{courseName, String.valueOf(credits)});

            Toast.makeText(this, "Course Inserted Successfully", Toast.LENGTH_SHORT).show();
            clearCourseFields();
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void insertEnrollment() {
        try {
            String studentIdStr = estudent_id.getText().toString().trim();
            String courseIdStr = ecourse_id.getText().toString().trim();
            String grade = egrade.getText().toString().trim().toUpperCase();

            if (studentIdStr.isEmpty() || courseIdStr.isEmpty() || grade.isEmpty()) {
                Toast.makeText(this, "Please fill all enrollment fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!grade.matches("[ABCDF]")) {
                Toast.makeText(this, "Grade must be A, B, C, D, or F", Toast.LENGTH_SHORT).show();
                return;
            }

            int studentId = Integer.parseInt(studentIdStr);
            int courseId = Integer.parseInt(courseIdStr);

            db.execSQL("INSERT INTO Enrollments (student_id, course_id, grade) VALUES(?, ?, ?)",
                    new String[]{String.valueOf(studentId), String.valueOf(courseId), grade});

            Toast.makeText(this, "Enrollment Added Successfully", Toast.LENGTH_SHORT).show();
            clearEnrollmentFields();
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void populateSampleData() {
        try {
            // Clear existing data first
            db.execSQL("DELETE FROM Enrollments");
            db.execSQL("DELETE FROM Courses");
            db.execSQL("DELETE FROM Students");

            // Insert sample students
            String[] students = {
                    "INSERT INTO Students (name, age, department, email) VALUES('Alice Johnson', 21, 'Computer Science', 'alice@example.com')",
                    "INSERT INTO Students (name, age, department, email) VALUES('Bob Smith', 23, 'Computer Science', 'bob@example.com')",
                    "INSERT INTO Students (name, age, department, email) VALUES('Charlie Brown', 20, 'Mathematics', 'charlie@example.com')",
                    "INSERT INTO Students (name, age, department, email) VALUES('Diana Prince', 22, 'Physics', 'diana@example.com')",
                    "INSERT INTO Students (name, age, department, email) VALUES('Edward Norton', 24, 'Mathematics', 'edward@example.com')",
                    "INSERT INTO Students (name, age, department, email) VALUES('Fiona Apple', 25, 'Computer Science', 'fiona@example.com')",
                    "INSERT INTO Students (name, age, department, email) VALUES('George Martin', 19, 'Physics', 'george@example.com')",
                    "INSERT INTO Students (name, age, department, email) VALUES('Hannah Montana', 21, 'Biology', 'hannah@example.com')"
            };

            for (String sql : students) {
                db.execSQL(sql);
            }

            // Insert sample courses
            String[] courses = {
                    "INSERT INTO Courses (course_name, credits) VALUES('Data Structures', 4)",
                    "INSERT INTO Courses (course_name, credits) VALUES('Calculus I', 3)",
                    "INSERT INTO Courses (course_name, credits) VALUES('Physics I', 4)",
                    "INSERT INTO Courses (course_name, credits) VALUES('Database Systems', 3)",
                    "INSERT INTO Courses (course_name, credits) VALUES('Biology Lab', 2)"
            };

            for (String sql : courses) {
                db.execSQL(sql);
            }

            // Insert sample enrollments
            String[] enrollments = {
                    "INSERT INTO Enrollments (student_id, course_id, grade) VALUES(1, 1, 'A')",
                    "INSERT INTO Enrollments (student_id, course_id, grade) VALUES(1, 4, 'B')",
                    "INSERT INTO Enrollments (student_id, course_id, grade) VALUES(2, 1, 'B')",
                    "INSERT INTO Enrollments (student_id, course_id, grade) VALUES(2, 2, 'A')",
                    "INSERT INTO Enrollments (student_id, course_id, grade) VALUES(3, 2, 'A')",
                    "INSERT INTO Enrollments (student_id, course_id, grade) VALUES(3, 3, 'C')",
                    "INSERT INTO Enrollments (student_id, course_id, grade) VALUES(4, 3, 'B')",
                    "INSERT INTO Enrollments (student_id, course_id, grade) VALUES(5, 2, 'A')",
                    "INSERT INTO Enrollments (student_id, course_id, grade) VALUES(6, 1, 'A')",
                    "INSERT INTO Enrollments (student_id, course_id, grade) VALUES(8, 5, 'B')"
            };

            for (String sql : enrollments) {
                db.execSQL(sql);
            }

            Toast.makeText(this, "Sample data populated successfully!", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error populating data: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void clearStudentFields() {
        ename.setText("");
        eage.setText("");
        edepartment.setText("");
        eemail.setText("");
    }

    private void clearCourseFields() {
        ecourse_name.setText("");
        ecredits.setText("");
    }

    private void clearEnrollmentFields() {
        estudent_id.setText("");
        ecourse_id.setText("");
        egrade.setText("");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null && db.isOpen()) {
            db.close();
        }
    }
}