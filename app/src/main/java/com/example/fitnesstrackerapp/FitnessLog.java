package com.example.fitnesstrackerapp;

public class FitnessLog {
    private String date;
    private int steps;
    private int calories;
    private String workoutType;

    public FitnessLog(String date, int steps, int calories, String workoutType) {
        this.date = date;
        this.steps = steps;
        this.calories = calories;
        this.workoutType = workoutType;
    }

    public String getDate() {
        return date;
    }

    public int getSteps() {
        return steps;
    }

    public int getCalories() {
        return calories;
    }

    public String getWorkoutType() {
        return workoutType;
    }
}
