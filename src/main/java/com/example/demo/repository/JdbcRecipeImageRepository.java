package com.example.demo.repository;

import com.example.demo.model.RecipeImage;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JdbcRecipeImageRepository
        implements RecipeImageRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcRecipeImageRepository(
            JdbcTemplate jdbcTemplate
    ) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Сохранение или замена фотографии
    @Override
    public void save(int recipeId, RecipeImage image) {
        String sql = """
                MERGE INTO recipe_images
                (recipe_id, image_data, content_type)
                KEY(recipe_id)
                VALUES (?, ?, ?)
                """;
        jdbcTemplate.update(
                sql,
                recipeId,
                image.imageData(),
                image.contentType()
        );
    }

    // Получение фотографии по ID рецепта
    @Override
    public Optional<RecipeImage> findByRecipeId(
            int recipeId
    ) {

        String sql = """
                SELECT image_data, content_type
                FROM recipe_images
                WHERE recipe_id = ?
                """;
        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new RecipeImage(rs.getBytes("image_data"), rs.getString("content_type")),
                recipeId
        ).stream().findFirst();
    }
}