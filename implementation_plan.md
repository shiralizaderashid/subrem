# Subscription Reminder App Architecture & Plan

This plan covers the initialization and architecture of the Spring Boot backend and the overall system for the Subscription Reminder application.

## Goal Description
Develop a scalable subscription reminder application that allows users to track subscriptions, convert currencies, view analytics, split costs with friends, and receive custom notifications (Push, Email, SMS) before trial or billing periods end.

## User Review Required
> [!IMPORTANT]
> Please review the proposed architecture, database schema, and project structure below. Once you approve, I will initialize the Spring Boot backend project in your workspace and start writing the code.

## Proposed Changes
We will structure the workspace into 2 major components:
- `subrem-backend`
- `subrem-mobile`

### Spring Boot Backend
- **Framework:** Spring Boot 3.x (Java 17/21), RESTful APIs
- **Database:** PostgreSQL (for relational data like Users, Subscriptions, Cards)
- **Caching & Message Queue:** Redis (essential for handling thousands of notification tasks concurrently via message queues)
- **Security:** Spring Security + JWT

### Database Schema (Initial Draft)
1. **users**: id, email, password_hash, default_currency, timezone, created_at, updated_at
2. **user_settings**: user_id, email_notif, push_notif, sms_notif, created_at, updated_at
3. **cards**: id, user_id, card_name, last_four, created_at, updated_at
4. **subscriptions**: id, user_id, name, amount, currency, billing_cycle_months, next_billing_date, is_trial, trial_end_date, card_id, status, created_at, updated_at
5. **custom_reminders**: id, subscription_id, days_before, type (email, push, sms), created_at, updated_at
6. **split_costs**: id, subscription_id, friend_name, split_amount, created_at, updated_at
7. **notification_logs**: id, user_id, subscription_id, type, status, scheduled_date, created_at, updated_at

## Verification Plan
### Automated Tests
- JUnit and Mockito for unit testing core backend services (e.g., Currency Converter, Scheduler).
- Integration tests for JPA repositories and endpoints.

### Manual Verification
- Run the backend locally, connect to PostgreSQL and Redis, and test the endpoints via Swagger/Postman.
