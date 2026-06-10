## 📌 Table of Contents

- [Module 1: Authentication & Session Management](#module-1-authentication--session-management)
  - [FR-001: User Login Authentication](#fr-001-user-login-authentication)
- [Module 2: Grocery List Management](#module-2-grocery-list-management)
  - [FR-002: Grocery List - Create Ingredient](#fr-002-grocery-list---create-ingredient)
  - [FR-003: Grocery List - Edit Ingredient](#fr-003-grocery-list---edit-ingredient)
  - [FR-004: Grocery List - Delete Ingredient](#fr-004-grocery-list---delete-ingredient)
  - [FR-005: Grocery List - Ingredient Reusability](#fr-005-grocery-list---ingredient-reusability)
- [Module 3: Recipe Management & Calculations](#module-3-recipe-management--calculations)
  - [FR-006: Recipe - Create Recipe](#fr-006-recipe---create-recipe)
  - [FR-007: Recipe - Edit Recipe](#fr-007-recipe---edit-recipe)
  - [FR-008: Recipe - Delete Recipe](#fr-008-recipe---delete-recipe)
  - [FR-009: Recipe Macro Calculation](#fr-009-recipe-macro-calculation)
- [Module 4: Meal Planning](#module-4-meal-planning)
  - [FR-010: Meal Planner - Daily View](#fr-010-meal-planner---daily-view)
  - [FR-011: Meal Planner - Weekly View](#fr-011-meal-planner---weekly-view)
  - [FR-012: Meal Planner - Remove Meal Assignment](#fr-012-meal-planner---remove-meal-assignment)
- [Module 5: Macro Tracking](#module-5-macro-tracking)
  - [FR-013: Macro Tracking - Meal Level](#fr-013-macro-tracking---meal-level)
  - [FR-014: Macro Tracking - Daily Level](#fr-014-macro-tracking---daily-level)
  - [FR-015: Macro Tracking - Weekly Level](#fr-015-macro-tracking---weekly-level)
- [Module 6: System Data Integrity](#module-6-system-data-integrity)
  - [FR-016: Data Integrity and Validation Rules](#fr-016-data-integrity-and-validation-rules)

---


## Module 1: Authentication & Session Management

### FR-001: User Login Authentication

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Login with valid username and password | Validate user can successfully login using registered username and password |
| 2 | Mandatory username validation | Validate login fails when username is empty |
| 3 | Mandatory password validation | Validate login fails when password is empty |
| 4 | Invalid username validation | Validate login fails when username does not exist |
| 5 | Invalid password validation | Validate login fails when password is incorrect |
| 6 | JWT token generation | Validate JWT token is generated after successful authentication |
| 7 | JWT token response validation | Validate generated JWT token is returned in login response |
| 8 | Authenticated API access | Validate APIs require a valid JWT token for access |
| 9 | Invalid JWT token validation | Validate requests with invalid JWT token are rejected |
| 10 | Session persistence validation | Validate user session remains active while JWT token is valid |

## Module 2: Grocery List Management

### FR-002: Grocery List - Create Ingredient

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Create grocery item with valid inputs | Validate user can add a grocery item with name, quantity, protein, carbohydrates, and fat |
| 2 | Mandatory grocery name validation | Validate grocery creation fails if name is empty |
| 3 | Duplicate grocery name validation | Validate grocery creation fails if a grocery item with the same name already exists for the user |
| 4 | Positive quantity validation | Validate grocery creation fails if quantity is less than or equal to zero |
| 5 | Non-negative macronutrients validation | Validate grocery creation fails if protein, carbohydrates, or fat is negative |
| 6 | Automatic calorie calculation | Validate backend automatically calculates calories as `(protein * 4) + (carbohydrates * 4) + (fat * 9)` |
| 7 | Secure grocery creation | Validate grocery item cannot be created without a valid JWT token |

### FR-003: Grocery List - Edit Ingredient

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Update grocery item quantity | Validate user can successfully update the quantity of an existing grocery item |
| 2 | Negative quantity validation | Validate grocery update fails if the new quantity is negative |
| 3 | Zero quantity validation | Validate grocery quantity can be updated to zero |
| 4 | Purchase inventory increase | Validate user can increase grocery inventory by adding quantity to the existing value |
| 5 | Unauthorized grocery update | Validate grocery update fails without a valid JWT token |

### FR-004: Grocery List - Delete Ingredient

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Delete grocery item | Validate user can successfully delete an existing grocery item |
| 2 | Non-existent grocery deletion | Validate deletion fails with appropriate error if grocery ID does not exist |
| 3 | Unauthorized grocery deletion | Validate grocery deletion fails without a valid JWT token |

### FR-005: Grocery List - Ingredient Reusability

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Reference same grocery in multiple recipes | Validate multiple distinct recipes can reference the same grocery item |
| 2 | Delete referenced grocery item validation | Validate system handles deletion of a grocery item that is referenced by active recipes (e.g. restrict deletion or handle cascade) |

## Module 3: Recipe Management & Calculations

### FR-006: Recipe - Create Recipe

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Create recipe with valid inputs | Validate user can create a recipe with a name, type (VEG/NON_VEG), and selected ingredients with quantities |
| 2 | Mandatory recipe name validation | Validate recipe creation fails if name is empty |
| 3 | Unique recipe name validation | Validate recipe creation fails if a recipe with the same name already exists for the user |
| 4 | Empty ingredient list validation | Validate recipe creation fails if the ingredient list is empty |
| 5 | Ingredient existence validation | Validate recipe creation fails if any selected ingredient does not exist in the user's grocery inventory |
| 6 | Ingredient required quantity validation | Validate recipe creation fails if required quantity of any ingredient is less than or equal to zero |
| 7 | Secure recipe creation | Validate recipe cannot be created without a valid JWT token |

### FR-007: Recipe - Edit Recipe

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Edit recipe details | Validate user can update the name, type, and ingredient list of an existing recipe |
| 2 | Unique recipe name on edit | Validate recipe update fails if updated name conflicts with another recipe of the same user |
| 3 | Invalid ingredient quantity on edit | Validate recipe update fails if any ingredient quantity is updated to a value less than or equal to zero |
| 4 | Unauthorized recipe update | Validate recipe update fails without a valid JWT token |

### FR-008: Recipe - Delete Recipe

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Delete recipe | Validate user can successfully delete an existing recipe |
| 2 | Non-existent recipe deletion | Validate deletion fails if recipe ID does not exist |
| 3 | Unauthorized recipe deletion | Validate recipe deletion fails without a valid JWT token |

### FR-009: Recipe Macro Calculation

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Get recipe details with ingredients | Validate recipe details API returns the names and quantities of ingredients |
| 2 | Calculate recipe total calories | Validate recipe total calories matches sum of `calories * quantity` for all containing ingredients |
| 3 | Calculate recipe total protein | Validate recipe total protein matches sum of `protein * quantity` for all containing ingredients |
| 4 | Calculate recipe total carbohydrates | Validate recipe total carbohydrates matches sum of `carbohydrates * quantity` for all containing ingredients |
| 5 | Calculate recipe total fat | Validate recipe total fat matches sum of `fat * quantity` for all containing ingredients |

## Module 4: Meal Planning

### FR-010: Meal Planner - Daily View

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Prepare meal with sufficient inventory | Validate meal is successfully prepared and status is PREPARED when all recipe ingredients are available in inventory |
| 2 | Deduct inventory on meal preparation | Validate grocery item quantities are deducted by the recipe's required quantities upon successful meal preparation |
| 3 | Insufficient inventory validation | Validate meal preparation is rejected (409 Conflict) if any ingredient quantity in grocery inventory is less than required |
| 4 | Retrieve meals for a specific date | Validate user can fetch all prepared meals for a specific query date (e.g. GET /api/meals?date=2026-06-01) |
| 5 | Display today's meals on dashboard | Validate dashboard API returns today's prepared meals |
| 6 | Unauthorized meal planning | Validate meal operations fail without a valid JWT token |

### FR-011: Meal Planner - Weekly View

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Retrieve weekly nutrition summary | Validate system calculates and returns correct totals of calories, protein, carbohydrates, and fat for all meals prepared in the last 7 days |
| 2 | Display weekly nutrition on dashboard | Validate dashboard API response returns the weekly nutrition totals |

### FR-012: Meal Planner - Remove Meal Assignment

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Remove/Delete a prepared meal assignment | Validate user can remove a prepared meal record, reversing or adjusting nutrition tracking logs |
| 2 | Unauthorized meal removal | Validate meal removal fails without a valid JWT token |

## Module 5: Macro Tracking

### FR-013: Macro Tracking - Meal Level

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Generate nutrition log for prepared meal | Validate a corresponding record in `nutrition_logs` is created with calculated calories, protein, carbohydrates, and fat when a meal is prepared |
| 2 | Match meal macros with recipe macros | Validate logged meal macros exactly equal the calculated total macros of the prepared recipe |

### FR-014: Macro Tracking - Daily Level

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Daily nutrition total calculation | Validate daily nutrition API returns the sum of calories, protein, carbohydrates, and fat for all meals on a given date |
| 2 | Dashboard daily nutrition validation | Validate dashboard API returns the correct daily nutrition totals matching the sum of today's meals |

### FR-015: Macro Tracking - Weekly Level

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Rolling 30-day nutrition total calculation | Validate rolling 30-day nutrition API returns the correct sum of calories, protein, carbohydrates, and fat for meals consumed in the last 30 days |
| 2 | Data retention limitation validation | Validate nutrition queries exclude records older than 30 days due to V1 retention limits |

## Module 6: System Data Integrity

### FR-016: Data Integrity and Validation Rules

| Sr. No. | KPI | Validation Function |
| :---: | :--- | :--- |
| 1 | Transaction atomic execution | Validate that meal creation, inventory deduction, and nutrition logging are executed within a single atomic database transaction |
| 2 | Transaction rollback on deduction failure | Validate that if any ingredient deduction fails (e.g. inventory goes below zero), the entire transaction is rolled back and no inventory is deducted |
| 3 | Concurrent meal preparation race conditions | Validate concurrent requests for the same or different meals do not cause inventory to drop below zero or corrupt values |
| 4 | Handling deleted recipe referenced by logs | Validate that deleting a recipe does not break historical nutrition logs associated with prepared meals |
| 5 | Database unique constraints validation | Validate database level unique constraints (e.g., unique username, unique recipe name per user) prevent duplicate insertions |
