# MealMate – Technical Product Requirements Document (PRD)

---

# 1. Problem Statement

Users who prepare meals at home often struggle to:

* Track available grocery inventory.
* Know whether they have sufficient ingredients before preparing meals.
* Monitor nutritional intake consistently.
* Maintain meal plans and recipes in a centralized system.
* Understand daily and weekly nutrition consumption.

Current approaches require multiple applications (notes, grocery lists, calorie trackers), resulting in poor visibility and inaccurate inventory tracking.

MealMate aims to provide a single platform that combines grocery inventory management, recipe management, meal planning, and nutrition tracking while automatically maintaining inventory levels and nutritional summaries.

---

# 2. Solution Overview

MealMate is an Android application that allows authenticated users to:

1. Manage grocery inventory.
2. Create recipes using existing grocery items.
3. Plan and prepare meals using recipes.
4. Automatically deduct grocery quantities upon meal preparation.
5. Track nutritional consumption based on prepared meals.
6. View daily, weekly, and rolling 30-day nutrition summaries.
7. Monitor remaining grocery inventory from a centralized dashboard.

## Technology Stack

### Frontend

* Android
* Jetpack Compose
* MVVM Architecture
* Retrofit
* Kotlin Coroutines
* Hilt Dependency Injection

### Backend

* Ktor
* JWT Authentication
* Exposed ORM or SQL Queries

### Database

* PostgreSQL

### Authentication

* Username + Password
* JWT Access Token

---

# 3. User Flow

## User Registration

1. User opens app.
2. User selects Sign Up.
3. User enters:

   * Username
   * Password
4. Backend validates uniqueness.
5. Password stored using bcrypt hashing.
6. User account created.
7. Success response returned.

---

## User Login

1. User enters username/password.
2. Backend validates credentials.
3. JWT token generated.
4. JWT returned.
5. App stores token securely.
6. User navigated to Home Dashboard.

---

## Grocery Management Flow

### Add Grocery Item

1. User opens Grocery Screen.
2. User clicks Add Grocery.
3. User enters:

   * Name
   * Quantity
   * Protein
   * Carbohydrates
   * Fat
4. Backend calculates calories automatically.
5. Grocery item saved.

### Update Quantity

1. User selects grocery item.
2. User updates quantity.
3. Quantity saved.
4. Inventory updated.

### Purchase Additional Inventory

1. User selects grocery item.
2. User chooses Increase Inventory.
3. Quantity added to existing quantity.
4. Inventory updated.

---

## Recipe Creation Flow

1. User opens Recipes.
2. User selects Create Recipe.
3. User enters:

   * Recipe Name
   * Recipe Type
4. System loads user's grocery inventory.
5. User selects grocery items.
6. User specifies required quantity per item.
7. Recipe saved.

### Validation

* Recipe name must be unique for the user.
* Selected ingredients must exist in grocery inventory.

---

## Meal Preparation Flow

1. User selects meal type:

   * Breakfast
   * Lunch
   * Snacks
   * Dinner
2. User selects recipe.
3. Backend retrieves recipe ingredients.
4. Inventory validation performed.
5. If all ingredients available:

   * Meal created
   * Inventory deducted
   * Nutrition records generated
6. If inventory insufficient:

   * Meal creation rejected
   * Error returned

---

## Dashboard Flow

When Home screen loads:

Backend returns:

* Today's meals
* Remaining inventory overview
* Daily nutrition totals
* Weekly nutrition totals
* Rolling 30-day nutrition totals

Dashboard displays all summaries.

---

# 4. API Design

## Authentication APIs

### POST /api/auth/signup

#### Request

```json
{
  "username": "john",
  "password": "password123"
}
```

#### Response

```json
{
  "message": "User created successfully"
}
```

#### Authentication

Not Required

---

### POST /api/auth/login

#### Request

```json
{
  "username": "john",
  "password": "password123"
}
```

#### Response

```json
{
  "accessToken": "jwt_token",
  "expiresIn": 86400
}
```

#### Authentication

Not Required

---

## Grocery APIs

### POST /api/groceries

#### Request

```json
{
  "name": "Eggs",
  "quantity": 10,
  "protein": 6,
  "carbohydrates": 1,
  "fat": 5
}
```

#### Response

```json
{
  "id": 1,
  "name": "Eggs",
  "quantity": 10,
  "protein": 6,
  "carbohydrates": 1,
  "fat": 5,
  "calories": 73
}
```

#### Authentication

Required

Bearer JWT

---

### GET /api/groceries

#### Response

```json
[
  {
    "id": 1,
    "name": "Eggs",
    "quantity": 10,
    "protein": 6,
    "carbohydrates": 1,
    "fat": 5,
    "calories": 73
  }
]
```

#### Authentication

Required

---

### PUT /api/groceries/{id}

#### Request

```json
{
  "quantity": 25
}
```

#### Response

```json
{
  "message": "Inventory updated"
}
```

#### Authentication

Required

---

### DELETE /api/groceries/{id}

#### Response

```json
{
  "message": "Deleted successfully"
}
```

#### Authentication

Required

---

## Recipe APIs

### POST /api/recipes

#### Request

```json
{
  "name": "Egg Bhurji",
  "type": "NON_VEG",
  "ingredients": [
    {
      "groceryId": 1,
      "quantity": 5
    }
  ]
}
```

#### Response

```json
{
  "id": 1,
  "name": "Egg Bhurji"
}
```

#### Authentication

Required

---

### GET /api/recipes

#### Response

```json
[
  {
    "id": 1,
    "name": "Egg Bhurji",
    "type": "NON_VEG",
    "ingredients": [
      {
        "groceryId": 1,
        "name": "Eggs",
        "quantity": 5
      }
    ]
  }
]
```

#### Authentication

Required

---

### PUT /api/recipes/{id}

#### Request

```json
{
  "name": "Egg Bhurji Deluxe",
  "type": "NON_VEG",
  "ingredients": [
    {
      "groceryId": 1,
      "quantity": 6
    }
  ]
}
```

#### Response

```json
{
  "message": "Recipe updated"
}
```

#### Authentication

Required

---

### DELETE /api/recipes/{id}

#### Response

```json
{
  "message": "Recipe deleted"
}
```

#### Authentication

Required

---

## Meal APIs

### POST /api/meals

#### Request

```json
{
  "mealDate": "2026-06-01",
  "mealType": "BREAKFAST",
  "recipeId": 1
}
```

#### Response

```json
{
  "mealId": 101,
  "status": "PREPARED"
}
```

#### Authentication

Required

---

### Inventory Validation Logic

For every ingredient:

```text
Inventory Quantity >= Recipe Required Quantity
```

If false:

```json
{
  "error": "Insufficient inventory for Eggs"
}
```

Return:

```http
409 Conflict
```

---

### GET /api/meals

#### Query Parameters

```text
?date=2026-06-01
```

#### Response

```json
[
  {
    "mealId": 101,
    "mealType": "BREAKFAST",
    "recipeName": "Egg Bhurji"
  }
]
```

#### Authentication

Required

---

## Dashboard APIs

### GET /api/dashboard

#### Response

```json
{
  "todayMeals": [],
  "dailyNutrition": {
    "calories": 1200,
    "protein": 80,
    "carbohydrates": 100,
    "fat": 40
  },
  "weeklyNutrition": {
    "calories": 8500,
    "protein": 500,
    "carbohydrates": 700,
    "fat": 300
  },
  "remainingInventory": [
    {
      "name": "Eggs",
      "quantity": 5
    }
  ]
}
```

#### Authentication

Required

---

## Nutrition APIs

### GET /api/nutrition/daily

#### Query

```text
?date=2026-06-01
```

#### Response

```json
{
  "calories": 1200,
  "protein": 80,
  "carbohydrates": 100,
  "fat": 40
}
```

---

### GET /api/nutrition/weekly

#### Response

```json
{
  "calories": 8500,
  "protein": 500,
  "carbohydrates": 700,
  "fat": 300
}
```

---

### GET /api/nutrition/rolling-30-days

#### Response

```json
{
  "calories": 35000,
  "protein": 2100,
  "carbohydrates": 2800,
  "fat": 1200
}
```

#### Authentication

Required

---

## Database Schema (Recommended)

### users

```sql
id UUID PK
username VARCHAR UNIQUE
password_hash VARCHAR
created_at TIMESTAMP
```

### groceries

```sql
id UUID PK
user_id UUID FK
name VARCHAR
quantity NUMERIC
protein NUMERIC
carbohydrates NUMERIC
fat NUMERIC
calories NUMERIC
created_at TIMESTAMP
```

### recipes

```sql
id UUID PK
user_id UUID FK
name VARCHAR
type VARCHAR
created_at TIMESTAMP
```

Unique Constraint:

```sql
(user_id, name)
```

### recipe_ingredients

```sql
id UUID PK
recipe_id UUID FK
grocery_id UUID FK
required_quantity NUMERIC
```

### meals

```sql
id UUID PK
user_id UUID FK
recipe_id UUID FK
meal_type VARCHAR
meal_date DATE
created_at TIMESTAMP
```

### nutrition_logs

```sql
id UUID PK
user_id UUID FK
meal_id UUID FK
calories NUMERIC
protein NUMERIC
carbohydrates NUMERIC
fat NUMERIC
created_at TIMESTAMP
```

---

# 5. Edge Cases

## Authentication

* Duplicate username registration.
* Invalid JWT token.
* Expired JWT token.
* Missing Authorization header.

---

## Grocery

* Negative quantity.
* Quantity equals zero.
* Duplicate grocery names.
* Updating quantity below zero.
* Extremely large inventory values.

---

## Recipe

* Empty ingredient list.
* Recipe name already exists for user.
* Ingredient references deleted grocery item.
* Ingredient quantity <= 0.

---

## Meal Planning

* Insufficient inventory.
* Multiple concurrent meal creations causing race conditions.
* Same recipe prepared multiple times.
* Meal date in the past.
* Meal date far in the future.

### Inventory Consistency Requirement

Meal creation and inventory deduction must execute within a single database transaction.

If any inventory deduction fails:

```text
Rollback entire transaction.
```

This prevents partial inventory updates.

---

## Nutrition

* Deleted recipe after meals already consumed.
* Deleted grocery item referenced by historical nutrition logs.
* Missing nutrition records.
* Data retention cleanup failures.

---

# 6. Limitations

## Version 1 Limitations

### Authentication

* No social login.
* No password reset.
* No email verification.

### Grocery Management

* No barcode scanning.
* No automatic inventory replenishment suggestions.
* No grocery categories.

### Recipe Management

* No recipe image uploads.
* No recipe sharing.
* No public recipe catalog.

### Meal Planning

* Single recipe per meal entry.
* No meal scheduling reminders.
* No recurring meal plans.

### Nutrition Tracking

* Only last 30 days retained.
* No micronutrient tracking.
* No weight-loss or fitness goal integrations.

### Dashboard

* No advanced analytics.
* No charts or trends in V1.
* No export to PDF/CSV.

### Technical Constraints

* Android only (no iOS/web support).
* Single-region PostgreSQL deployment.
* JWT access token only (no refresh token support in V1).
* Offline mode not supported.
