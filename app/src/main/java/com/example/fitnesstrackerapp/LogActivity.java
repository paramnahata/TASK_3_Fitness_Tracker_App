package com.example.fitnesstrackerapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LogActivity extends AppCompatActivity {

    EditText etSteps, etCalories, etWorkout;
    Button btnSave;

    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log);

        etSteps = findViewById(R.id.etSteps);
        etCalories = findViewById(R.id.etCalories);
        etWorkout = findViewById(R.id.etWorkout);
        btnSave = findViewById(R.id.btnSave);

        dbHelper = new DBHelper(this);

        btnSave.setOnClickListener(v -> {
            String steps = etSteps.getText().toString().trim();
            String calories = etCalories.getText().toString().trim();
            String workout = etWorkout.getText().toString().trim();

            if (TextUtils.isEmpty(steps) || TextUtils.isEmpty(calories) || TextUtils.isEmpty(workout)) {
                Toast.makeText(LogActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else {
                boolean inserted = dbHelper.insertLog(DBHelper.getTodayDate(),
                        Integer.parseInt(steps), Integer.parseInt(calories), workout);
                if (inserted) {
                    Toast.makeText(LogActivity.this, "Log saved!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(LogActivity.this, "Failed to save log.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
