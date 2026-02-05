package com.example.assignment.service;

import com.example.assignment.dto.TaskDTO;
import com.example.assignment.entity.Role;
import com.example.assignment.entity.Task;
import com.example.assignment.entity.User;
import com.example.assignment.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * TaskService: Contains the business logic for managing tasks.
 * It sits between the Controller and the Repository (Database).
 */
@Service // Marks this class as a Service component
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository repository; // Used to talk to the database

    // Fetch all tasks based on the user's role
    public List<TaskDTO> getAllTasks(User user) {
        List<Task> tasks;
        if (user.getRole() == Role.ADMIN) {
            // Admin can see everyone's tasks
            tasks = repository.findAll();
        } else {
            // Regular users only see their own tasks
            tasks = repository.findByOwner(user);
        }
        // Convert the list of Task entities to TaskDTOs
        return tasks.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    // Get a single task by ID
    public TaskDTO getTaskById(String id, User user) {
        Task task = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found")); // Error if task doesn't exist

        checkAccess(user, task); // Ensure user is allowed to see this task
        return mapToDTO(task);
    }

    // Create and save a new task
    public TaskDTO createTask(TaskDTO request, User owner) {
        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .owner(owner) // Set the owner to the current logged-in user
                .build();
        Task saved = repository.save(task); // Save to MongoDB
        return mapToDTO(saved);
    }

    // Update an existing task
    public TaskDTO updateTask(String id, TaskDTO request, User user) {
        Task task = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        checkAccess(user, task); // Security check

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        Task updated = repository.save(task); // Update changes in MongoDB
        return mapToDTO(updated);
    }

    // Delete a task
    public void deleteTask(String id, User user) {
        Task task = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        checkAccess(user, task); // Security check
        repository.delete(task); // Remove from MongoDB
    }

    // Helper method: Check if user has permission to access the task
    private void checkAccess(User user, Task task) {
        // If user is NOT Admin AND user is NOT the owner of the task -> Deny Access
        if (user.getRole() != Role.ADMIN && !task.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to access this task");
        }
    }

    // Helper method: Convert Task (Database Entity) to TaskDTO (Data Transfer
    // Object)
    private TaskDTO mapToDTO(Task task) {
        return TaskDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .ownerId(task.getOwner().getId())
                .createdAt(task.getCreatedAt())
                .build();
    }
}
