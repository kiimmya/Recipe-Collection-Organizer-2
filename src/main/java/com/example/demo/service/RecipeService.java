package com.example.demo.service;

import com.example.demo.model.Category;
import com.example.demo.model.Ingredient;
import com.example.demo.model.Recipe;
import com.example.demo.model.RecipeForm;
import com.example.demo.repository.RecipeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class RecipeService {

    private final RecipeRepository repository;

    private final RecipeImageService imageService;

    public RecipeService(RecipeRepository repository, RecipeImageService imageService) {
        this.repository = repository;
        this.imageService = imageService;
    }

    // Получение категорий
    public List<Category> categories() {
        return repository.categories();
    }

    // Получение и фильтрация рецептов
    public List<Recipe> list(Integer categoryId) {
        return repository.list(categoryId);
    }

    // Получение рецепта по ID
    public Recipe get(int id) {
        return repository.find(id).orElseThrow(() -> new RecipeNotFoundException("Recipe not found."));
    }

    // Добавление и редактирование
    @Transactional
    public Recipe save(Integer id, RecipeForm form) {

        // Проверка существования рецепта
        if (id != null) {
            get(id);
        }
        // Проверка названия
        if (form.name() == null || form.name().isBlank() || form.name().length() > 100) {
            throw new InvalidRecipeException("Enter a recipe name up to 100 characters.");
        }
        // Проверка времени приготовления
        if (form.cookingTime() == null || form.cookingTime() <= 0) {
            throw new InvalidRecipeException("Cooking time must be positive.");
        }
        // Проверка категории
        Category category = categories().stream().filter(c -> Objects.equals(c.id(), form.categoryId())).findFirst().orElseThrow(() ->
                        new InvalidRecipeException("Please select a valid category."));

        // Проверка описания
        if (form.description() == null ||
                form.description().isBlank() ||
                form.description().length() > 4000) {
            throw new InvalidRecipeException("Enter cooking instructions up to 4000 characters.");
        }

        // Преобразование строки в список ингредиентов
        List<Ingredient> ingredients = Arrays.stream(
                        Objects.toString(form.ingredients(), "").split(","))
                .map(String::strip)
                .filter(item -> !item.isBlank())
                .map(item -> item.toLowerCase(Locale.ROOT))
                .distinct()
                .map(Ingredient::new)
                .toList();

        // Проверка ингредиентов
        if (ingredients.isEmpty()) {
            throw new InvalidRecipeException("Add at least one ingredient.");
        }

        if (ingredients.stream().anyMatch(item -> item.name().length() > 100)) {
            throw new InvalidRecipeException("An ingredient cannot exceed 100 characters.");
        }

        // Создание объекта рецепта
        Recipe recipe = new Recipe(
                id == null ? 0 : id,
                form.name().strip(),
                category,
                form.cookingTime(),
                ingredients,
                form.description().strip()
        );

        // Сохранение рецепта в базе
        int savedId = repository.save(recipe);
        return get(savedId);
    }

    // Удаление рецепта
    public void delete(int id) {
        if (!repository.delete(id)) {
            throw new RecipeNotFoundException("Recipe not found.");
        }
    }

    // Сохранение рецепта вместе с фотографией
    @Transactional
    public Recipe saveWithImage(Integer id, RecipeForm form, MultipartFile image) {
        Recipe savedRecipe = save(id, form);
        imageService.saveImage(savedRecipe.id(), image);
        return savedRecipe;
    }
}