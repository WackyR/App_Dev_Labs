package com.example.studentattendanceclasssummary;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    //All UI elements
    private EditText etStudentName;
    private CheckBox cbPresent;
    private Button btnAddRecord;
    private Button btnShowSummary;
    private TextView tvDisplayArea;

    //Array to store records
    private ArrayList<AttendanceRecord> attendanceList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View rootView = findViewById(R.id.main);
        int initialPaddingLeft = rootView.getPaddingLeft();
        int initialPaddingTop = rootView.getPaddingTop();
        int initialPaddingRight = rootView.getPaddingRight();
        int initialPaddingBottom = rootView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    initialPaddingLeft + systemBars.left,
                    initialPaddingTop + systemBars.top,
                    initialPaddingRight + systemBars.right,
                    initialPaddingBottom + systemBars.bottom
            );
            return insets;
        });

        // Initialize UI elements
        etStudentName = findViewById(R.id.etStudentName);
        cbPresent = findViewById(R.id.cbPresent);
        btnAddRecord = findViewById(R.id.btnAddRecord);
        btnShowSummary = findViewById(R.id.btnShowSummary);
        tvDisplayArea = findViewById(R.id.tvDisplayArea);

        //Initialize list
        attendanceList = new ArrayList<>();
        
        //Add Record Event Listener
        btnAddRecord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addAttendanceRecord();
            }
        });
        btnShowSummary.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                displaySummaryAndRecords();
            }
        });
    }

    private void addAttendanceRecord() {
        String studentName = etStudentName.getText().toString();
        String trimmedStudentName = studentName.trim();
        if (trimmedStudentName.isEmpty()) {
            Toast.makeText(this, "Please enter a student name", Toast.LENGTH_SHORT).show();
            return;
        }
        boolean isPresent = cbPresent.isChecked();
        AttendanceRecord record = new AttendanceRecord(trimmedStudentName, isPresent);
        attendanceList.add(record);
        etStudentName.setText("");
        cbPresent.setChecked(false);
        refreshRecordListDisplay();
    }

    private int countPresentRecords() {
        int presentCount = 0;
        for (AttendanceRecord record : attendanceList) {
            if (record.isPresent()) {
                presentCount++;
            }
        }
        return presentCount;
    }

    private void refreshRecordListDisplay() {
        StringBuilder sb = new StringBuilder();
        sb.append("Attendance Records:\n");
        if (attendanceList.isEmpty()) {
            sb.append("No records to display.\n");
        } else {
            for (int i = 0; i < attendanceList.size(); i++) {
                AttendanceRecord r = attendanceList.get(i);
                sb.append(i + 1).append(". ")
                        .append(r.getStudentName()).append(" - ")
                        .append(r.isPresent() ? "Present" : "Absent").append("\n");
            }
        }
        tvDisplayArea.setText(sb.toString());
    }

    private void displaySummaryAndRecords() {
        int totalRecords = attendanceList.size();
        int presentCount = countPresentRecords();
        int absentCount = totalRecords - presentCount;

        StringBuilder sb = new StringBuilder();

        // List existing entries
        sb.append("--- RECORDED ATTENDANCE ---\n");
        if (attendanceList.isEmpty()) {
            sb.append("No records added yet.\n");
        } else {
            for (int i = 0; i < attendanceList.size(); i++) {
                AttendanceRecord r = attendanceList.get(i);
                sb.append(i + 1).append(". ")
                        .append(r.getStudentName()).append(" - ")
                        .append(r.isPresent() ? "Present" : "Absent")
                        .append("\n");
            }
        }
        sb.append("\n--- ATTENDANCE SUMMARY ---\n");
        sb.append("Total Records: ").append(totalRecords).append("\n");
        sb.append("Present: ").append(presentCount).append("\n");
        sb.append("Absent: ").append(absentCount).append("\n");

        // Zero-division guard and floating-point percentage calculation
        if (totalRecords > 0) {
            double percentage = (100.0 * presentCount) / totalRecords;
            sb.append(String.format(Locale.US, "Attendance Percentage: %.1f%%", percentage));
        } else {
            sb.append("Attendance Percentage: N/A");
        }

        tvDisplayArea.setText(sb.toString());
    }
}
