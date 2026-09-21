package com.healthmateai.healthmateai.repository;

import com.healthmateai.healthmateai.entity.Food;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FoodRepository extends JpaRepository<Food, Long> {
    // Spring reads this method NAME and writes the SQL "WHERE name LIKE %x%" for us
    List<Food> findByNameContainingIgnoreCase(String name);
}
