package com.healthmateai.healthmateai.service;

import com.healthmateai.healthmateai.dto.FoodResponse;
import com.healthmateai.healthmateai.entity.Food;
import com.healthmateai.healthmateai.repository.FoodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FoodService {

    private final FoodRepository foodRepository;

    public List<FoodResponse> getAllFoods() {
        return foodRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<FoodResponse> searchFoods(String query) {
        return foodRepository.findByNameContainingIgnoreCase(query).stream()
                .map(this::toResponse)
                .toList();
    }

    private FoodResponse toResponse(Food food) {
        return new FoodResponse(
                food.getId(), food.getName(), food.getServingDescription(),
                food.getCalories(), food.getProtein(), food.getCarbs(),
                food.getFat(), food.getFiber()
        );
    }
}
