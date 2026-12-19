package com.example.demo.model;

import java.util.List;

public record Recipe(
        int id,
        String name,
        Category category,
        int cookingTime,
        List<Ingredient> ingredients,
        String description
) {

    public Recipe {
        ingredients = List.copyOf(ingredients);
    }
    public String getImageUrl() {
        return switch (id) {
            case 1 -> "/images/tomato_pasta.jpg";
            case 2 -> "/images/cheesecake.jpg";
            case 3 -> "/images/croissant.jpg";
            default -> "/images/default.jpg";
        };
    }
}