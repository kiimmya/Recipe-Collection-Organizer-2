package com.example.demo.controller;

import com.example.demo.model.Ingredient;
import com.example.demo.model.Recipe;
import com.example.demo.model.RecipeForm;

import com.example.demo.service.InvalidRecipeException;
import com.example.demo.service.RecipeService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.stream.Collectors;

@Controller
public class RecipeWebController {

    private final RecipeService recipeService;

    public RecipeWebController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    // Главная страница пользователя
    @GetMapping({"/", "/recipes", "/ui/recipes"})
    public String showRecipes(
            @RequestParam(required = false) Integer category,
            Model model
    ) {
        model.addAttribute("recipes", recipeService.list(category));
        model.addAttribute("categories", recipeService.categories());
        model.addAttribute("selected", category);
        return "recipes";
    }

    // Страница отдельного рецепта
    @GetMapping("/recipes/{id}")
    public String showRecipeDetails(
            @PathVariable int id,
            Model model
    ) {
        model.addAttribute("recipe", recipeService.get(id));
        return "detail";
    }

    // Панель администратора
    @GetMapping("/admin")
    public String showAdminPanel(Model model) {
        model.addAttribute("recipes", recipeService.list(null));
        return "admin";
    }

    // Форма добавления рецепта
    @GetMapping("/admin/new")
    public String showAddForm(Model model) {
        RecipeForm form = new RecipeForm(
                "",
                1,
                null,
                "",
                ""
        );
        return showEditor(null, form, model);
    }

    // Форма редактирования рецепта
    @GetMapping("/admin/edit/{id}")
    public String showEditForm(
            @PathVariable int id,
            Model model
    ) {
        Recipe recipe = recipeService.get(id);
        String ingredients = recipe.ingredients()
                .stream()
                .map(Ingredient::name)
                .collect(Collectors.joining(", "));

        RecipeForm form = new RecipeForm(
                recipe.name(),
                recipe.category().id(),
                recipe.cookingTime(),
                ingredients,
                recipe.description()
        );
        return showEditor(id, form, model);
    }

    // Общая форма добавления и редактирования
    private String showEditor(
            Integer id,
            RecipeForm form,
            Model model
    ) {
        model.addAttribute("id", id);
        model.addAttribute("form", form);
        model.addAttribute("categories", recipeService.categories());
        return "editor";
    }

    // Сохранение рецепта
    @PostMapping("/admin/save")
    public String saveRecipe(
            @RequestParam(required = false) Integer id,
            @ModelAttribute("form") RecipeForm form,
            @RequestParam(value = "image", required = false) MultipartFile image, Model model) {
        try {
            recipeService.saveWithImage(id, form, image);
            return "redirect:/admin";
        } catch (InvalidRecipeException exception) {
            model.addAttribute("message", exception.getMessage());
            return showEditor(id, form, model);
        }
    }

    // Удаление рецепта
    @PostMapping("/admin/delete/{id}")
    public String deleteRecipe(
            @PathVariable int id
    ) {
        recipeService.delete(id);
        return "redirect:/admin";
    }
}