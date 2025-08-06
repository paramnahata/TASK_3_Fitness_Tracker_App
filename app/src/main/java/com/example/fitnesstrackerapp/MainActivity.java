package com.example.fitnesstrackerapp;

import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    TextView tvSteps, tvCalories, tvWorkout;
    Button btnAddLog, btnViewProgress;
    EditText etWeight;
    Chronometer workoutTimer;
    BarChart barChart;

    DBHelper dbHelper;

    // Step counter
    SensorManager sensorManager;
    Sensor stepSensor;
    SensorEventListener stepListener;
    int totalSteps = 0;
    boolean isSensorPresent = false;

    boolean isTimerRunning = false;
    double userWeight = 70.0; // default

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvSteps = findViewById(R.id.tvSteps);
        tvCalories = findViewById(R.id.tvCalories);
        tvWorkout = findViewById(R.id.tvWorkout);
        btnAddLog = findViewById(R.id.btnAddLog);
        btnViewProgress = findViewById(R.id.btnViewProgress);
        workoutTimer = findViewById(R.id.workoutTimer);
        barChart = findViewById(R.id.barChart);

        dbHelper = new DBHelper(this);

        setupChart();
        setupStepCounter();
        setupWorkoutTimer();
        updateTodayData();

        btnAddLog.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, LogActivity.class);
            startActivity(intent);
        });

        btnViewProgress.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, ProgressActivity.class);
            startActivity(intent);
        });
    }

    private void updateTodayData() {
        String today = DBHelper.getTodayDate();
        FitnessLog log = dbHelper.getLogByDate(today);

        if (log != null) {
            tvSteps.setText("Steps: " + log.getSteps());
            tvCalories.setText("Calories: " + log.getCalories());
            tvWorkout.setText("Workout: " + log.getWorkoutType());
        } else {
            tvSteps.setText("Steps: -");
            tvCalories.setText("Calories: -");
            tvWorkout.setText("Workout: -");
        }
    }

    private void setupChart() {
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        int[] weeklySteps = {4500, 6200, 3900, 7800, 5500, 6900, 8000};
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

        for (int i = 0; i < weeklySteps.length; i++) {
            entries.add(new BarEntry(i, weeklySteps[i]));
            labels.add(days[i]);
        }

        BarDataSet dataSet = new BarDataSet(entries, "Steps");
        dataSet.setColor(ContextCompat.getColor(this, R.color.teal_700));
        BarData data = new BarData(dataSet);
        data.setBarWidth(0.9f);

        barChart.setData(data);
        barChart.setFitBars(true);
        barChart.getDescription().setEnabled(false);
        barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        barChart.getAxisRight().setEnabled(false);
        barChart.animateY(1000);
        barChart.invalidate();
    }

    private void setupStepCounter() {
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null) {
            stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
            isSensorPresent = true;
        } else {
            Toast.makeText(this, "Step Counter Sensor not available!", Toast.LENGTH_SHORT).show();
        }

        stepListener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent sensorEvent) {
                totalSteps = (int) sensorEvent.values[0];
                tvSteps.setText("Steps: " + totalSteps);
            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int i) { }
        };
    }

    private void setupWorkoutTimer() {
        workoutTimer.setOnClickListener(v -> {
            if (!isTimerRunning) {
                workoutTimer.setBase(SystemClock.elapsedRealtime());
                workoutTimer.start();
                isTimerRunning = true;
                Toast.makeText(this, "Workout started", Toast.LENGTH_SHORT).show();
            } else {
                workoutTimer.stop();
                isTimerRunning = false;

                long elapsedMillis = SystemClock.elapsedRealtime() - workoutTimer.getBase();
                double timeHours = elapsedMillis / 3600000.0;

                try {
                    userWeight = Double.parseDouble(etWeight.getText().toString());
                } catch (Exception e) {
                    userWeight = 70.0;
                }

                double MET = 5.0;
                int caloriesBurned = (int) (MET * userWeight * timeHours);

                tvCalories.setText("Calories: " + caloriesBurned);
                tvWorkout.setText("Workout: Walking");
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isSensorPresent)
            sensorManager.registerListener(stepListener, stepSensor, SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isSensorPresent)
            sensorManager.unregisterListener(stepListener);
    }
}
