package com.flightplanner.reservation.dto;

import jakarta.validation.constraints.NotBlank;

public class MealPreferenceUpdateRequest {

    @NotBlank
    private String mealPreference;

    public String getMealPreference() {
        return mealPreference;
    }

    public void setMealPreference(String mealPreference) {
        this.mealPreference = mealPreference;
    }
}


