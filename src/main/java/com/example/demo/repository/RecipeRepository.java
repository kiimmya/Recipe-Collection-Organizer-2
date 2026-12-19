package com.example.demo.repository;

import com.example.demo.model.Category;
import com.example.demo.model.Recipe;

import java.util.List;
import java.util.Optional;

public interface RecipeRepository {
    List<Category> categories();
    List<Recipe> list(Integer categoryId);
    Optional<Recipe> find(int id);
    int save(Recipe recipe);
    boolean delete(int id);
}