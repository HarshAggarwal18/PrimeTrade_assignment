# 📖 Code Implementation Guide

## 🏗️ Architecture Overview

The backend uses a **Layered Architecture**:

1.  **Controller (Waiter)**: Takes the order and passes it to the kitchen.
2.  **Service (Chef)**: Cooks the food (Process Logic, Calculations).
3.  **Repository (Pantry/Fridge)**: Gets ingredients (Data) from the Database.
4.  **Database (MongoDB)**: Where the food is stored.

## 📂 Key Components

- **`com.example.assignment.entity`**:
    - **`User.java`**: `@Document(collection = "users")` - Users with String IDs.
    - **`Task.java`**: `@Document(collection = "tasks")` - Tasks linked to users via `@DBRef`.

- **`com.example.assignment.repository`**:
    - Extends `MongoRepository<Type, String>`.
    - Handles CRUD operations automatically.

- **`com.example.assignment.security`**:
    - **`JwtUtils.java`**: Generates and validates JWT tokens.
    - **`JwtAuthenticationFilter.java`**: Intercepts requests to enforce security.

## 🔄 Request Flow Example: "Creating a Task"

1.  **Frontend**: User sends `POST /api/v1/tasks` with JSON.
2.  **`JwtAuthenticationFilter`**: Validates the token.
3.  **`TaskController`**: Calls `taskService.createTask()`.
4.  **`TaskService`**: Creates a new `Task`, sets the owner, and calls `repository.save()`.
5.  **`TaskRepository`**: Saves the document to MongoDB.
