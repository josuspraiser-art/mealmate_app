# Project Scope - MealMate V1

This document outlines the in-scope functional requirements and technical scope for MealMate Version 1.

---

## 1. Functional Scope

### User Authentication & Sessions
- User registration with unique username and bcrypt-hashed password.
- JWT-based authentication for secure API endpoints.
- Secure, token-based session persistence.

### Grocery Inventory Management
- CRUD operations for grocery items (Name, Quantity, Protein, Carbs, Fat).
- Automatic database-level calorie calculation: `(protein * 4) + (carbs * 4) + (fat * 9)`.
- Manual inventory stock adjustments (direct updates and purchase increases).

### Recipe Management & Calculations
- CRUD operations for recipes (Name, Type [VEG/NON_VEG], and required ingredient quantities).
- Auto-calculation of recipe macros and calories based on constituent ingredient ratios.
- Uniqueness validation for recipe names per user.

### Meal Planning & Execution
- Meal assignment (Breakfast, Lunch, Snacks, Dinner) associated with a recipe.
- Real-time recipe ingredient availability check against grocery inventory.
- Atomic execution of meal creation, inventory deduction, and nutrition logging in a single database transaction.

### Dashboard & Nutrition Tracking
- Core dashboard aggregation: today's meals, remaining inventory status, daily nutrition, and weekly totals.
- Rolling 30-day historical nutrition summaries (calories, protein, carbs, fat).

---

## 2. Technical Scope
- **Backend:** Ktor server framework in Kotlin.
- **Database:** PostgreSQL with JetBrains Exposed ORM or raw SQL queries.
- **Security:** Stateless JWT authentication tokens.
