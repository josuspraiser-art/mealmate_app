# Project Boundaries - MealMate V1

This document outlines the boundaries, exclusions, and out-of-scope elements for MealMate Version 1.

---

## 1. Excluded Features (Out of Scope)

### Authentication
- No social sign-on (OAuth, Google, Apple).
- No password recovery, reset, or change flows.
- No email verification or two-factor authentication (2FA).

### Grocery Management
- No barcode scanning or integration with external grocery APIs.
- No automated inventory replenishment alerts or suggestions.
- No grouping of groceries into categories or aisles.

### Recipe Management
- No recipe images or media upload/hosting.
- No recipe sharing, collaborations, or public catalogs.

### Meal Planning
- Only single recipe execution per meal entry (no combining recipes inside a single breakfast/lunch).
- No calendar scheduling reminders or notifications.
- No recurring meal schedules.

### Nutrition & Analytics
- Data retention capped at the rolling 30-day window (older logs are excluded or pruned).
- No micronutrient (vitamins, minerals) tracking.
- No external health/fitness integration (Google Fit, Fitbit, Apple Health).
- No advanced dashboard charts, trends, or exports (PDF/CSV).

---

## 2. Technical Limitations
- **Multi-platform:** Built for Android client consumers only (no iOS or Web support).
- **Architecture:** Single-region PostgreSQL database deployment (no horizontal partitioning or multi-master replication).
- **Session:** JWT Access token only (no refresh token support).
- **Network:** Requires an active internet connection (no offline synchronization or offline caching support).
