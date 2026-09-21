package com.healthmateai.healthmateai.exception;

public class WorkoutPlanNotFoundException extends RuntimeException {
    public WorkoutPlanNotFoundException(String message) {
        super(message);
    }
}
