package com.example.assignment.controller;

import com.example.assignment.dto.TaskDTO;
import com.example.assignment.entity.User;
import com.example.assignment.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * TaskController: Handles incoming HTTP requests for tasks.
 * It's like a waiter that takes orders (requests) from customers (frontend)
 * and passes them to the kitchen (Service layer).
 */
@RestController // Marks this class as a controller that returns JSON responses
@RequestMapping("/api/v1/tasks") // All endpoints in this class start with /api/v1/tasks
@RequiredArgsConstructor // Automatically creates a constructor for 'final' fields (Dependency Injection)
public class TaskController {

    private final TaskService service;

    // Get all tasks. If user is Admin, they get everything. If regular user, only
    // their own.
    @GetMapping
    public ResponseEntity<List<TaskDTO>> getAllTasks(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getAllTasks(user));
    }

    // Get a specific task by its ID
    @GetMapping("/{id}")
    public ResponseEntity<TaskDTO> getTaskById(
            @PathVariable String id, // Takes the 'id' from the URL path
            @AuthenticationPrincipal User user) { // Injects the currently logged-in user
        return ResponseEntity.ok(service.getTaskById(id, user));
    }

    // Create a new task
    @PostMapping
    public ResponseEntity<TaskDTO> createTask(
            @RequestBody TaskDTO request, // Takes task data from the request body (JSON)
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.createTask(request, user));
    }

    // Update an existing task
    @PutMapping("/{id}")
    public ResponseEntity<TaskDTO> updateTask(
            @PathVariable String id,
            @RequestBody TaskDTO request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.updateTask(id, request, user));
    }

    // Delete a task (Delete the task by its ID)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable String id,
            @AuthenticationPrincipal User user) {
        service.deleteTask(id, user);
        return ResponseEntity.noContent().build(); // Returns 204 No Content success status
    }
}
