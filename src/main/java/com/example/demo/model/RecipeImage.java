package com.example.demo.model;

public record RecipeImage(
        byte[] imageData,
        String contentType) {
}