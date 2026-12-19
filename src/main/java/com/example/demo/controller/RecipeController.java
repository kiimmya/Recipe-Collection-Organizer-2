package com.example.demo.controller;

import com.example.demo.model.Recipe;
import com.example.demo.model.RecipeForm;
import com.example.demo.service.RecipeService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    // Получение всех рецептов
    @GetMapping
    public List<Recipe> getAllRecipes(
            @RequestParam(required = false)
            Integer category
    ) {
        return recipeService.list(category);
    }

    // Получение одного рецепта
    @GetMapping("/{id}")
    public Recipe getRecipeById(
            @PathVariable int id
    ) {
        return recipeService.get(id);
    }

    // Добавление рецепта
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Recipe addRecipe(
            @RequestBody RecipeForm form
    ) {
        return recipeService.save(null, form);
    }

    // Редактирование рецепта
    @PutMapping("/{id}")
    public Recipe updateRecipe(
            @PathVariable int id,
            @RequestBody RecipeForm form
    ) {
        return recipeService.save(id, form);
    }

    // Удаление рецепта
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecipe(
            @PathVariable int id
    ) {
        recipeService.delete(id);
    }
}