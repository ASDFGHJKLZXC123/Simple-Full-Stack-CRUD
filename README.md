# Task Tracker Demo

This repository contains a lightweight full-stack task management application built to demonstrate core CRUD, authentication, querying, and integration skills.

## Stack

- Backend: Java, Spring Boot, Spring Data JPA, Spring Security, Swagger, JUnit
- Database: MySQL by default, H2 in tests
- Frontend: Angular 8, TypeScript, Bootstrap
- Frontend tests: Jasmine and Karma

## Core Features

- User registration with hashed passwords and login through HTTP Basic authentication
- Tasks are scoped per account — each user only sees and manages their own tasks
- Full task CRUD including title, description, status, priority, due date, creator, assignee, and category
- Filtering and sorting by status, priority, assignee, category, due date, and free-text search
- Dashboard summary endpoint with task counts and aggregation by priority and category, scoped to the logged-in user
- Pagination for large task lists

## Database Design

Main tables:

- `users`: id, name, email, password_hash
- `categories`: id, name, description
- `tasks`: id, title, description, status, priority, due_date, created_at, updated_at, creator_id, assignee_id, category_id

Indexes are declared on the `tasks` table for:

- `status`
- `priority`
- `dueDate`
- `assignee_id`
- `creator_id`
- `category_id`

These fields are the primary filter and join dimensions used by the UI and API. Indexing them demonstrates performance awareness for common query paths such as dashboard counts, assignee views, status lanes, and due-date-based sorting.

## Backend

The REST API exposes:

- `POST /api/auth/register`
- `GET /api/auth/me`
- `GET /api/tasks`
- `GET /api/tasks/{id}`
- `POST /api/tasks`
- `PUT /api/tasks/{id}`
- `PATCH /api/tasks/{id}/status`
- `DELETE /api/tasks/{id}`
- `GET /api/users`
- `GET /api/users/{id}`
- `POST /api/users`
- `PUT /api/users/{id}`
- `DELETE /api/users/{id}`
- `GET /api/categories`
- `GET /api/categories/{id}`
- `POST /api/categories`
- `PUT /api/categories/{id}`
- `DELETE /api/categories/{id}`
- `GET /api/dashboard/summary`

Swagger UI is available at `http://localhost:8080/swagger-ui.html`.

### MySQL configuration

Set environment variables if you do not want the defaults from `application.properties`:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Default URL:

`jdbc:mysql://localhost:3306/task_tracker?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true`

> `allowPublicKeyRetrieval=true` is required for MySQL 8 with the default authentication plugin.

## Frontend

The Angular app lives in the `frontend/` directory and expects the API at `http://localhost:8080/api`.

SPA component structure:

- Login page for registration and Basic-auth sign-in
- Shared navigation bar for routed sections
- Dashboard page for summary cards and category/priority breakdowns
- Task list page for filtering, sorting, pagination, and status changes
- Task form page for create and edit workflows

## Run

Backend:

```bash
mvn spring-boot:run
```

Seeded users for local login:

- `alice@example.com / password123`
- `brian@example.com / password123`
- `diana@example.com / password123`

Frontend:

Angular 8 requires Node 12. Use [nvm](https://github.com/nvm-sh/nvm) to switch before running:

```bash
nvm use 12
cd frontend
npm install
npm start
```

If nvm is not yet initialised in your shell, add this to `~/.zshrc` or `~/.bashrc` and reopen the terminal:

```bash
export NVM_DIR="$HOME/.nvm"
[ -s "$NVM_DIR/nvm.sh" ] && \. "$NVM_DIR/nvm.sh"
```

## Test

Backend:

```bash
mvn test
```

Frontend:

```bash
cd frontend
npm test
```
