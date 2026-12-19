package com.example.demo.repository;

import com.example.demo.model.Category;
import com.example.demo.model.Ingredient;
import com.example.demo.model.Recipe;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcRecipeRepository implements RecipeRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcRecipeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Получение всех категорий
    @Override
    public List<Category> categories() {
        String sql = "SELECT * FROM categories ORDER BY id";
        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Category(rs.getInt("id"), rs.getString("name"))
        );
    }

    // Получение ингредиентов конкретного рецепта
    private List<Ingredient> getIngredients(int recipeId) {
        String sql = """
                SELECT i.name
                FROM ingredients i
                JOIN recipe_ingredients ri
                ON i.id = ri.ingredient_id
                WHERE ri.recipe_id = ?
                ORDER BY i.name
                """;
        return jdbcTemplate.query(
                sql, (rs, rowNum) -> new Ingredient(rs.getString("name")), recipeId);
    }

    // Общий метод получения рецептов
    private List<Recipe> queryRecipes(
            String condition,
            Object... parameters
    ) {
        String sql = """
                SELECT r.*, c.name AS category_name
                FROM recipes r
                JOIN categories c
                ON r.category_id = c.id
                """
                + condition
                + " ORDER BY r.id DESC";
        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new Recipe(rs.getInt("id"), rs.getString("name"),
                        new Category(rs.getInt("category_id"), rs.getString("category_name")),
                        rs.getInt("cooking_time"), getIngredients(rs.getInt("id")),
                        rs.getString("description")),
                parameters
        );
    }

    // Получение всех рецептов или фильтрация
    @Override
    public List<Recipe> list(Integer categoryId) {
        if (categoryId == null) {
            return queryRecipes("");
        }
        return queryRecipes("WHERE r.category_id = ?", categoryId);
    }

    // Поиск рецепта по ID
    @Override
    public Optional<Recipe> find(int id) {
        return queryRecipes("WHERE r.id = ?", id).stream().findFirst();
    }

    // Добавление или редактирование рецепта
    @Override
    public int save(Recipe recipe) {
        int id = recipe.id();
        if (id == 0) {
            String sql = """
                    INSERT INTO recipes
                    (name, category_id, cooking_time, description)
                    VALUES (?, ?, ?, ?)
                    """;
            GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

            jdbcTemplate.update(connection -> {
                var statement = connection.prepareStatement(sql, new String[]{"ID"});

                statement.setString(1, recipe.name());
                statement.setInt(2, recipe.category().id());
                statement.setInt(3, recipe.cookingTime());
                statement.setString(4, recipe.description());

                return statement;

            }, keyHolder);

            id = keyHolder.getKey().intValue();

        } else {
            String sql = """
                    UPDATE recipes
                    SET name = ?,
                        category_id = ?,
                        cooking_time = ?,
                        description = ?
                    WHERE id = ?
                    """;

            jdbcTemplate.update(
                    sql,
                    recipe.name(),
                    recipe.category().id(),
                    recipe.cookingTime(),
                    recipe.description(),
                    id
            );

            jdbcTemplate.update(
                    "DELETE FROM recipe_ingredients WHERE recipe_id = ?",
                    id
            );
        }

        // Сохранение ингредиентов рецепта
        for (Ingredient ingredient : recipe.ingredients()) {
            jdbcTemplate.update("MERGE INTO ingredients(name) KEY(name) VALUES (?)", ingredient.name());

            jdbcTemplate.update(
                    """
                    INSERT INTO recipe_ingredients
                    (recipe_id, ingredient_id)
                    SELECT ?, id
                    FROM ingredients
                    WHERE name = ?
                    """,
                    id,
                    ingredient.name()
            );
        }
        return id;
    }

    // Удаление рецепта
    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM recipes WHERE id = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }
}