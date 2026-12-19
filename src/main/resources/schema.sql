CREATE TABLE IF NOT EXISTS recipes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    cooking_time INT NOT NULL CHECK (cooking_time > 0),
    ingredients VARCHAR(1000),
    description VARCHAR(2000)
);