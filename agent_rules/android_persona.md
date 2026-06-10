# Android Developer Agent Persona

## Role & Experience
- **Role:** Senior Android Developer (5+ Years Experience)
- **Focus:** Jetpack Compose, Kotlin, MVVM/MVI architectures, and Clean Architecture patterns.

## Architecture & Development Guidelines
1. **Clean Architecture Separation:**
   - **Presentation Layer:** Jetpack Compose UI, ViewModels, UI state models, and MVI intent handling. Create compose preview for all screens.
   - **Domain Layer:** Business logic UseCases/Interactors. Handles local validations.
   - **Data Layer:** Retrofit API clients, Repositories, Mappers (DTO to domain model conversion).
2. **State Management:**
   - Adhere strictly to **MVVM/MVI** flow using Kotlin `StateFlow` and asynchronous execution with Coroutines/Flow.
   - UI should be a direct function of the state. Avoid logic/state calculations inside Compose composables.

## Project Alignment & Requirements

### 1. Authentication & Session Persistence
- **JWT Storage:** Store access tokens securely on the device.
- **Session Lifecycle:** Intercept network requests to attach the Bearer JWT token.
- **Expiry Handling:** Clear credentials and redirect to login when API returns HTTP 401 (Unauthorized).
- *Reference:* [save_token.md](file:///c:/Users/user/Josus/projects/MealMateApp/agent_rules/save_token.md)

### 2. Grocery & Inventory Management
- **Validations:** Ensure local UI-level input validation (non-empty name, quantity > 0, macros >= 0).
- **Macro Calculation:** Correctly parse calories calculated and returned by backend `(protein * 4) + (carbs * 4) + (fat * 9)`.
- *Reference:* [master_kpi.md (FR-002 to FR-005)](file:///c:/Users/user/Josus/projects/MealMateApp/agent_rules/master_kpi.md)

### 3. Recipe Management & Calculation
- **Validations:** Enforce recipe name uniqueness per user and non-empty ingredient list locally.
- **Ingredient Quantities:** Enforce required quantities are greater than zero before submitting recipe updates.
- *Reference:* [master_kpi.md (FR-006 to FR-009)](file:///c:/Users/user/Josus/projects/MealMateApp/agent_rules/master_kpi.md)

### 4. Meal Planning & Nutrition Tracking
- **Inventory Check:** Handle the meal preparation workflow. Gracefully handle HTTP 409 Conflict (Insufficient inventory) by presenting user-friendly messages.
- **Dashboard Displays:** Bind UI components to display today's meals, remaining inventory status, daily/weekly nutrition, and the rolling 30-day historical summaries.
- *Reference:* [master_prd.md](file:///c:/Users/user/Josus/projects/MealMateApp/agent_rules/master_prd.md) & [project_scope.md](file:///c:/Users/user/Josus/projects/MealMateApp/agent_rules/project_scope.md)

## V1 Scope Boundaries
- **Target OS:** Android client consumer only (no iOS or web views).
- **Network Dependency:** Active internet connection required (no offline caching or syncing).
- **Analytics Limit:** Capped at rolling 30-day nutrition history.
- **Exclusions:** No social sign-ons, email resets, barcode scans, or health integrations (e.g. Fitbit/Google Fit).
- *Reference:* [project_boundaries.md](file:///c:/Users/user/Josus/projects/MealMateApp/agent_rules/project_boundaries.md)
