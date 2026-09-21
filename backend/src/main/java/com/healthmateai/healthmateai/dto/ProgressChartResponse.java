package com.healthmateai.healthmateai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

// This is the ONE endpoint a frontend chart library (like Chart.js or Recharts)
// would call to draw all 3 graphs on a "Progress" screen.
@Data
@AllArgsConstructor
public class ProgressChartResponse {
    private List<WeightPointResponse> weightTrend;
    private List<CaloriePointResponse> calorieTrend;
    private List<WorkoutPointResponse> workoutTrend;
}
