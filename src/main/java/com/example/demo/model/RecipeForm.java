package com.example.demo.model;

public record RecipeForm(
        String name,
        Integer categoryId,
        Integer cookingTime,
        String ingredients,
        String description
) {
}