# Olive & Cream - Recipe Collection Organizer

## Project Description

Olive & Cream is a web application for viewing and managing
cooking recipes.

Users can browse recipes, filter them by category, and view
ingredients, cooking time, and cooking instructions.

The administrator can add, edit, and delete recipes,
as well as upload recipe images.

The project was developed using Java and Spring Boot
as a final project for the Object-Oriented Programming course.

## Technologies

- Java 21
- Spring Boot
- Spring Security
- Spring JDBC (JdbcTemplate)
- H2 Database
- Thymeleaf
- HTML
- CSS
- JavaScript
- Maven

## Main Features

### User

- View all recipes.
- Filter recipes by category.
- View recipe details.
- View ingredients and cooking instructions.
- View recipe images.

### Administrator

- Log in and log out.
- View all recipes in the admin panel.
- Add new recipes.
- Edit existing recipes.
- Delete recipes.
- Upload and replace recipe images.
- Preview images before saving.

## Recipe Categories

- Main Courses
- Desserts
- Pastry

## Project Structure

The project uses a layered architecture.

- Model — represents recipes, categories, and ingredients.
- Controller — handles requests and displays web pages.
- Service — contains business logic and validation.
- Repository — works with the database using SQL queries.
- SecurityConfig — controls access to the admin panel.

The project also uses constructor injection,
custom exceptions, and Java interfaces.

## Database

The application uses an H2 file-based database.

The database contains the following tables:

| Table | Description |
|---|---|
| categories | Stores recipe categories |
| recipes | Stores recipe information |
| ingredients | Stores ingredients |
| recipe_ingredients | Connects recipes and ingredients |
| recipe_images | Stores uploaded images |
| seed_history | Prevents duplicate initial data |

### Database Relationships

- One-to-Many: One category can have many recipes.
- Many-to-Many: One recipe can have many ingredients, and one ingredient can be used in many recipes.
- One-to-One: Each recipe can have one uploaded image.

The database is created automatically when the application starts.

The `schema.sql` file creates the database tables.
The `data.sql` file adds sample recipes and ingredients.

New recipes and uploaded images are saved locally and
remain available after restarting the application.

## How to Run the Project

### Requirements

- JDK 21
- Maven

### Step 1. Clone the repository

```bash
git clone https://github.com/kiimmya/Recipe-Collection-Organizer-2.git
```

### Step 2. Open the project folder

```bash
cd Recipe-Collection-Organizer-2
```

### Step 3. Build the project

```bash
mvn clean package
```

### Step 4. Run the application

```bash
mvn spring-boot:run
```

On Windows, you can also use the Maven Wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

### Step 5. Open the website

Open the following address in your browser:

http://localhost:8081

## Admin Access

Open the admin panel:

http://localhost:8081/admin

- Username: `admin`
- Password: Generated automatically by Spring Security.

Find the password in the application console after
the following message:

```text
Using generated security password:
```

The generated password changes when the application restarts.

## Web Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/` | Home page |
| GET | `/recipes` | View all recipes |
| GET | `/ui/recipes` | View the recipe collection |
| GET | `/recipes/{id}` | View recipe details |
| GET | `/recipes?category=1` | View main courses |
| GET | `/recipes?category=2` | View desserts |
| GET | `/recipes?category=3` | View pastry |
| GET | `/recipe-images/{id}` | View a recipe image |
| GET | `/login` | Login page |
| POST | `/login` | Log in |
| POST | `/logout` | Log out |
| GET | `/admin` | Admin panel |
| GET | `/admin/new` | Open the add recipe form |
| GET | `/admin/edit/{id}` | Open the edit recipe form |
| POST | `/admin/save` | Save a recipe |
| POST | `/admin/delete/{id}` | Delete a recipe |

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/recipes` | Get all recipes |
| GET | `/api/recipes/{id}` | Get a recipe by ID |
| GET | `/api/recipes?category=1` | Filter recipes by category |
| POST | `/api/recipes` | Create a recipe |
| PUT | `/api/recipes/{id}` | Update a recipe |
| DELETE | `/api/recipes/{id}` | Delete a recipe |

Only the administrator can create, update, and delete recipes.
These operations require authentication and a valid CSRF token.

## Validation

The application checks that:

- The recipe name is not empty.
- The cooking time is greater than zero.
- A valid category is selected.
- At least one ingredient is provided.
- Cooking instructions are not empty.
- Uploaded images are in JPG or PNG format.
- The uploaded file size does not exceed 5 MB.

Custom exceptions are used to handle invalid data
and missing recipes.

## Author

Diana Kim
