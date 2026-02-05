package com.example.assignment.repository;

import com.example.assignment.entity.Task;
import com.example.assignment.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface TaskRepository extends MongoRepository<Task, String> {
    List<Task> findByOwner(User owner);
}
