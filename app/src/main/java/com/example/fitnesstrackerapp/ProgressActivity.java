package com.example.fitnesstrackerapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;

import java.util.ArrayList;

public class ProgressActivity extends AppCompatActivity {

    BarChart barChart;
    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        barChart = findViewById(R.id.barChart);
        dbHelper = new DBHelper(this);

        ArrayList<FitnessLog> logs = dbHelper.getLast7DaysLogs();
        ArrayList<BarEntry> entries = new ArrayList<>();

        for (int i = 0; i < logs.size(); i++) {
            entries.add(new BarEntry(i, logs.get(i).getSteps()));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Steps in last 7 days");
        dataSet.setColor(getResources().getColor(R.color.teal_700));
        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.9f);

        barChart.setData(barData);
        barChart.setFitBars(true);
        barChart.animateY(1000);

        Description desc = new Description();
        desc.setText("Your Weekly Steps Progress");
        barChart.setDescription(desc);
    }
}
