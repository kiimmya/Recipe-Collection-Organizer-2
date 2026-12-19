package com.example.demo.controller;

import com.example.demo.model.Recipe;
import com.example.demo.model.RecipeImage;

import com.example.demo.service.RecipeImageService;
import com.example.demo.service.RecipeService;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Optional;

@RestController
public class RecipeImageController {

    private final RecipeImageService imageService;

    private final RecipeService recipeService;

    public RecipeImageController(
            RecipeImageService imageService,
            RecipeService recipeService
    ) {
        this.imageService = imageService;
        this.recipeService = recipeService;
    }

    @GetMapping("/recipe-images/{id}")
    public ResponseEntity<byte[]> getRecipeImage(
            @PathVariable int id
    ) {

        Optional<RecipeImage> image = imageService.getImage(id);

        // Если фотография есть в базе данных
        if (image.isPresent()) {
            RecipeImage recipeImage = image.get();
            return ResponseEntity.ok().contentType(MediaType.parseMediaType(recipeImage.contentType()))
                    .cacheControl(CacheControl.noStore())
                    .header("X-Content-Type-Options", "nosniff")
                    .body(recipeImage.imageData());
        }

        // Если фотографии нет,
        // используем стандартное изображение
        Recipe recipe = recipeService.get(id);
        return ResponseEntity.status(302).location(URI.create(recipe.getImageUrl()))
                .cacheControl(CacheControl.noStore())
                .build();
    }
}