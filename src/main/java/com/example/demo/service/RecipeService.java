package com.example.demo.service;

import com.example.demo.model.Recipe;

import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.dao.EmptyResultDataAccessException;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Service
public class RecipeService {

    private final JdbcTemplate jdbcTemplate;

    public RecipeService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Recipe> getAllRecipes() {
        String sql = "SELECT * FROM recipes ORDER BY id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Recipe.class));
    }


    public Recipe getRecipeById(int id) {
        String sql = "SELECT * FROM recipes WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(Recipe.class), id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }


    public Recipe addRecipe(Recipe recipe) {
        validateRecipe(recipe);
        String sql = """
                INSERT INTO recipes
                (name, category, cooking_time,
                 ingredients, description)
                VALUES (?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, recipe.getName());
            ps.setString(2, recipe.getCategory());
            ps.setInt(3, recipe.getCookingTime());
            ps.setString(4, recipe.getIngredients());
            ps.setString(5, recipe.getDescription());

            return ps;
        }, keyHolder);

        recipe.setId(keyHolder.getKey().intValue());
        return recipe;
    }


    public Recipe updateRecipe(int id, Recipe recipe) {
        if (getRecipeById(id) == null) {
            return null;
        }

        validateRecipe(recipe);

        String sql = """
                UPDATE recipes
                SET name = ?,
                    category = ?,
                    cooking_time = ?,
                    ingredients = ?,
                    description = ?
                WHERE id = ?
                """;

        int rows = jdbcTemplate.update(
                sql,
                recipe.getName(),
                recipe.getCategory(),
                recipe.getCookingTime(),
                recipe.getIngredients(),
                recipe.getDescription(),
                id
        );

        if (rows == 0) {
            return null;
        }

        return getRecipeById(id);
    }


    public boolean deleteRecipe(int id) {
        String sql = "DELETE FROM recipes WHERE id = ?";
        int rows = jdbcTemplate.update(sql, id);
        return rows > 0;
    }


    private void validateRecipe(Recipe recipe) {
        if (recipe.getName() == null || recipe.getName().isBlank()) {
            throw new IllegalArgumentException("Recipe name cannot be empty.");
        }

        if (recipe.getCategory() == null || recipe.getCategory().isBlank()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }

        if (recipe.getCookingTime() <= 0) {
            throw new IllegalArgumentException("Cooking time must be positive.");
        }
    }
}