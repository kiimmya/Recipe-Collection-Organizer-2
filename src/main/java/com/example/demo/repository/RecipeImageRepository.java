package com.example.demo.repository;

import com.example.demo.model.RecipeImage;

import java.util.Optional;

public interface RecipeImageRepository {
    void save(int recipeId, RecipeImage image);
    Optional<RecipeImage> findByRecipeId(int recipeId);

}