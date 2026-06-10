# MealMate Backend – API Specification

This document details the API endpoints, authorization scheme, request/response JSON payloads, and error codes exposed by the MealMate Ktor backend.

---

## Base URLs

* **Local Machine (Server):** `http://localhost:8080`
* **Android Emulator Access:** `http://10.0.2.2:8080`

---

## Authentication & Authorization

All protected routes require a JSON Web Token (JWT) sent via the `Authorization` header:

```http
Authorization: Bearer <access_token>
```

---

## 1. Authentication APIs

### Register Account
* **Endpoint:** `POST /api/auth/signup`
* **Authentication:** None
* **Request Payload (`AuthRequest`):**
  ```json
  {
    "username": "john_doe",
    "password": "securepassword123"
  }
  ```
* **Success Response (201 Created):**
  ```json
  {
    "message": "User created successfully"
  }
  ```
* **Error Responses:**
  * `400 Bad Request` (Empty credentials): `{"error": "Username/Password cannot be empty"}`
  * `409 Conflict` (Username taken): `{"error": "Username already exists"}`

---

### User Login
* **Endpoint:** `POST /api/auth/login`
* **Authentication:** None
* **Request Payload (`AuthRequest`):**
  ```json
  {
    "username": "john_doe",
    "password": "securepassword123"
  }
  ```
* **Success Response (200 OK):**
  ```json
  {
    "accessToken": "eyJhbGciOi...",
    "expiresIn": 86400
  }
  ```
* **Error Responses:**
  * `400 Bad Request` (Invalid credentials): `{"error": "Invalid username or password"}`

---

## 2. Grocery List Management APIs

### Create Grocery Item
* **Endpoint:** `POST /api/groceries`
* **Authentication:** Required
* **Request Payload (`GroceryRequest`):**
  ```json
  {
    "name": "Eggs",
    "quantity": 10.0,
    "protein": 6.0,
    "carbohydrates": 1.0,
    "fat": 5.0
  }
  ```
* **Success Response (201 Created):**
  * *Note: Calories are automatically calculated as `(protein * 4) + (carbohydrates * 4) + (fat * 9)`.*
  ```json
  {
    "id": "7f884bfb-d98c-4a37-b4d2-7c30932221b6",
    "name": "Eggs",
    "quantity": 10.0,
    "protein": 6.0,
    "carbohydrates": 1.0,
    "fat": 5.0,
    "calories": 73.0
  }
  ```
* **Error Responses:**
  * `400 Bad Request` (Validation issue): `{"error": "Quantity must be greater than zero"}`
  * `409 Conflict` (Duplicate item): `{"error": "Grocery item with name 'Eggs' already exists"}`

---

### Get All Grocery Items
* **Endpoint:** `GET /api/groceries`
* **Authentication:** Required
* **Success Response (200 OK):**
  ```json
  [
    {
      "id": "7f884bfb-d98c-4a37-b4d2-7c30932221b6",
      "name": "Eggs",
      "quantity": 10.0,
      "protein": 6.0,
      "carbohydrates": 1.0,
      "fat": 5.0,
      "calories": 73.0
    }
  ]
  ```

---

### Update Grocery Quantity
* **Endpoint:** `PUT /api/groceries/{id}`
* **Authentication:** Required
* **Request Payload (`QuantityRequest`):**
  ```json
  {
    "quantity": 15.0
  }
  ```
* **Success Response (200 OK):**
  ```json
  {
    "message": "Inventory updated"
  }
  ```
* **Error Responses:**
  * `400 Bad Request` (Negative quantity): `{"error": "Quantity cannot be negative"}`
  * `404 Not Found`: `{"error": "Grocery item not found"}`

---

### Delete Grocery Item
* **Endpoint:** `DELETE /api/groceries/{id}`
* **Authentication:** Required
* **Success Response (200 OK):**
  ```json
  {
    "message": "Deleted successfully"
  }
  ```
* **Error Responses:**
  * `404 Not Found`: `{"error": "Grocery item not found"}`
  * `409 Conflict` (Referenced in recipe): `{"error": "Cannot delete grocery item referenced in active recipes"}`

---

## 3. Recipe Management APIs

### Create Recipe
* **Endpoint:** `POST /api/recipes`
* **Authentication:** Required
* **Request Payload (`RecipeRequest`):**
  ```json
  {
    "name": "Egg Toast",
    "type": "NON_VEG",
    "ingredients": [
      {
        "groceryId": "7f884bfb-d98c-4a37-b4d2-7c30932221b6",
        "quantity": 2.0
      }
    ]
  }
  ```
* **Success Response (201 Created):**
  ```json
  {
    "id": "a90bb6de-199f-431f-bc87-c03adff7a6ad",
    "name": "Egg Toast"
  }
  ```
* **Error Responses:**
  * `400 Bad Request` (Validation issue): `{"error": "Recipe ingredients list cannot be empty"}`
  * `409 Conflict` (Duplicate recipe name): `{"error": "Recipe with name 'Egg Toast' already exists"}`

---

### Get All Recipes
* **Endpoint:** `GET /api/recipes`
* **Authentication:** Required
* **Success Response (200 OK):**
  ```json
  [
    {
      "id": "a90bb6de-199f-431f-bc87-c03adff7a6ad",
      "name": "Egg Toast",
      "type": "NON_VEG",
      "ingredients": [
        {
          "groceryId": "7f884bfb-d98c-4a37-b4d2-7c30932221b6",
          "name": "Eggs",
          "quantity": 2.0
        }
      ]
    }
  ]
  ```

---

### Update Recipe
* **Endpoint:** `PUT /api/recipes/{id}`
* **Authentication:** Required
* **Request Payload (`RecipeRequest`):**
  ```json
  {
    "name": "Egg Toast Deluxe",
    "type": "NON_VEG",
    "ingredients": [
      {
        "groceryId": "7f884bfb-d98c-4a37-b4d2-7c30932221b6",
        "quantity": 3.0
      }
    ]
  }
  ```
* **Success Response (200 OK):**
  ```json
  {
    "message": "Recipe updated"
  }
  ```
* **Error Responses:**
  * `404 Not Found`: `{"error": "Recipe not found"}`
  * `409 Conflict` (Name conflict): `{"error": "Recipe with name 'Egg Toast Deluxe' already exists"}`

---

### Delete Recipe
* **Endpoint:** `DELETE /api/recipes/{id}`
* **Authentication:** Required
* **Success Response (200 OK):**
  ```json
  {
    "message": "Recipe deleted"
  }
  ```
* **Error Responses:**
  * `404 Not Found`: `{"error": "Recipe not found"}`

---

## 4. Meal Planning APIs

### Prepare Meal (Log & Deduct Inventory)
* **Endpoint:** `POST /api/meals`
* **Authentication:** Required
* **Request Payload (`MealRequest`):**
  ```json
  {
    "mealDate": "2026-06-30",
    "mealType": "BREAKFAST",
    "recipeId": "a90bb6de-199f-431f-bc87-c03adff7a6ad"
  }
  ```
* **Success Response (201 Created):**
  * *Note: Deducts inventory and logs nutrition aggregates atomically.*
  ```json
  {
    "mealId": "f9b8c7d6-e5f4-3d2c-1b0a-9f8e7d6c5b4a",
    "status": "PREPARED"
  }
  ```
* **Error Responses:**
  * `400 Bad Request` (Invalid payload): `{"error": "Recipe ID is required"}`
  * `404 Not Found`: `{"error": "Recipe not found"}`
  * `409 Conflict` (Out of stock): `{"error": "Insufficient inventory for Eggs"}`

---

### Get Meals by Date
* **Endpoint:** `GET /api/meals`
* **Query Parameters:** `date=YYYY-MM-DD` (Required)
* **Authentication:** Required
* **Success Response (200 OK):**
  ```json
  [
    {
      "mealId": "f9b8c7d6-e5f4-3d2c-1b0a-9f8e7d6c5b4a",
      "mealType": "BREAKFAST",
      "recipeName": "Egg Toast"
    }
  ]
  ```
* **Error Responses:**
  * `400 Bad Request` (Missing/Invalid date): `{"error": "Date parameter is required"}`

---

### Remove Meal Assignment
* **Endpoint:** `DELETE /api/meals/{id}`
* **Authentication:** Required
* **Success Response (200 OK):**
  ```json
  {
    "message": "Deleted successfully"
  }
  ```
* **Error Responses:**
  * `404 Not Found`: `{"error": "Meal not found"}`

---

## 5. Dashboard & Nutrition Aggregate APIs

### Get Daily Nutrition Totals
* **Endpoint:** `GET /api/nutrition/daily`
* **Query Parameters:** `date=YYYY-MM-DD` (Optional, defaults to today's server date)
* **Authentication:** Required
* **Success Response (200 OK):**
  ```json
  {
    "calories": 712.0,
    "protein": 40.0,
    "carbohydrates": 84.0,
    "fat": 24.0
  }
  ```

---

### Get Weekly Nutrition Totals (Rolling 7 Days)
* **Endpoint:** `GET /api/nutrition/weekly`
* **Query Parameters:** `date=YYYY-MM-DD` (Optional, defaults to today's server date)
* **Authentication:** Required
* **Success Response (200 OK):**
  ```json
  {
    "calories": 1068.0,
    "protein": 60.0,
    "carbohydrates": 126.0,
    "fat": 36.0
  }
  ```

---

### Get Rolling 30-Day Nutrition Totals
* **Endpoint:** `GET /api/nutrition/rolling-30-days`
* **Query Parameters:** `date=YYYY-MM-DD` (Optional, defaults to today's server date)
* **Authentication:** Required
* **Success Response (200 OK):**
  ```json
  {
    "calories": 1424.0,
    "protein": 80.0,
    "carbohydrates": 168.0,
    "fat": 48.0
  }
  ```

---

### Get Unified Dashboard Overview
* **Endpoint:** `GET /api/dashboard`
* **Query Parameters:** `date=YYYY-MM-DD` (Optional, defaults to today's server date)
* **Authentication:** Required
* **Success Response (200 OK):**
  ```json
  {
    "todayMeals": [
      {
        "mealId": "f9b8c7d6-e5f4-3d2c-1b0a-9f8e7d6c5b4a",
        "mealType": "BREAKFAST",
        "recipeName": "Egg Toast"
      }
    ],
    "dailyNutrition": {
      "calories": 712.0,
      "protein": 40.0,
      "carbohydrates": 84.0,
      "fat": 24.0
    },
    "weeklyNutrition": {
      "calories": 1068.0,
      "protein": 60.0,
      "carbohydrates": 126.0,
      "fat": 36.0
    },
    "remainingInventory": [
      {
        "name": "Eggs",
        "quantity": 10.0
      },
      {
        "name": "Bread",
        "quantity": 0.0
      }
    ]
  }
  ```
