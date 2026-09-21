package com.healthmateai.healthmateai.repository;

import com.healthmateai.healthmateai.entity.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
}
