-- Categories --
INSERT INTO categories (id, name)
SELECT 1, 'Main Courses'
WHERE NOT EXISTS (
    SELECT 1 FROM seed_history WHERE id = 1
);

INSERT INTO categories (id, name)
SELECT 2, 'Desserts'
WHERE NOT EXISTS (
    SELECT 1 FROM seed_history WHERE id = 1
);

INSERT INTO categories (id, name)
SELECT 3, 'Pastry'
WHERE NOT EXISTS (
    SELECT 1 FROM seed_history WHERE id = 1
);

-- Recipes --
INSERT INTO recipes
(id, name, category_id, cooking_time, description)
SELECT
    1, 'Tomato Pasta', 1, 30,
'1. Boil 200 g of pasta until tender.
2. Cook three chopped tomatoes in olive oil.
3. Add the pasta to the sauce.
4. Serve with grated cheese.'
WHERE NOT EXISTS (
    SELECT 1 FROM seed_history WHERE id = 1
);

INSERT INTO recipes
(id, name, category_id, cooking_time, description)
SELECT
    2, 'Cheesecake', 2, 60,
'1. Crush 150 g of biscuits.
2. Mix with 60 g of melted butter.
3. Press the mixture into a cake tin.
4. Mix 400 g of cream cheese with 80 g of sugar.
5. Spread the filling over the base and chill.'
WHERE NOT EXISTS (
    SELECT 1 FROM seed_history WHERE id = 1
);

INSERT INTO recipes
(id, name, category_id, cooking_time, description)
SELECT
    3, 'Butter Croissant', 3, 30,
'1. Preheat the oven to 190 degrees Celsius.
2. Cut ready-made croissant dough into triangles.
3. Roll each triangle and brush with butter.
4. Bake until golden brown.'
WHERE NOT EXISTS (
    SELECT 1 FROM seed_history WHERE id = 1
);

-- Ingredients --
INSERT INTO ingredients (id, name)
SELECT v.id, v.name
FROM (VALUES
    (1, 'pasta'),
    (2, 'tomatoes'),
    (3, 'cheese'),
    (4, 'olive oil'),
    (5, 'biscuits'),
    (6, 'butter'),
    (7, 'cream cheese'),
    (8, 'sugar'),
    (9, 'croissant dough')
) AS v(id, name)
WHERE NOT EXISTS (
    SELECT 1 FROM seed_history WHERE id = 1
);

-- Recipe and ingredient relationships
INSERT INTO recipe_ingredients
(recipe_id, ingredient_id)
SELECT v.recipe_id, v.ingredient_id
FROM (VALUES
    (1, 1),
    (1, 2),
    (1, 3),
    (1, 4),
    (2, 5),
    (2, 6),
    (2, 7),
    (2, 8),
    (3, 6),
    (3, 9)
) AS v(recipe_id, ingredient_id)
WHERE NOT EXISTS (
    SELECT 1 FROM seed_history WHERE id = 1
);

INSERT INTO seed_history (id)
SELECT 1
WHERE NOT EXISTS (
    SELECT 1 FROM seed_history WHERE id = 1
);