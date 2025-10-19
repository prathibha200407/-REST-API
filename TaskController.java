package com.prathi.taskapi;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    @Autowired
    private TaskRepository taskRepository;

    // Get all tasks or by id
    @GetMapping
    public List<Task> getTasks(@RequestParam(value = "id", required = false) String id) {
        if (id == null) {
            return taskRepository.findAll();
        } else {
            Optional<Task> task = taskRepository.findById(id);
            return task.map(List::of).orElse(List.of());
        }
    }

    // Create or update a Task
    @PutMapping
    public Task putTask(@RequestBody Task task) {
        // Only allow 'echo' commands as a basic security check
        if (task.getCommand() != null && !task.getCommand().trim().startsWith("echo ")) {
            throw new IllegalArgumentException("Only 'echo' commands are allowed");
        }
        return taskRepository.save(task);
    }

    // Delete a task by ID
    @DeleteMapping
    public void deleteTask(@RequestParam String id) {
        taskRepository.deleteById(id);
    }

    // Search tasks by name (partial match)
    @GetMapping("/search")
    public List<Task> searchTasksByName(@RequestParam String name) {
        List<Task> result = taskRepository.findByNameContaining(name);
        if (result.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, 
                "No tasks found with name: " + name
            );
        }
        return result;
    }

    // Add a TaskExecution (simulate command execution)
    @PutMapping("/{id}/execution")
    public Task addTaskExecution(@PathVariable String id, @RequestBody TaskExecution execution) {
        Optional<Task> taskOpt = taskRepository.findById(id);
        if (taskOpt.isPresent()) {
            Task task = taskOpt.get();
            // Simulate command execution
            if (task.getCommand() != null && task.getCommand().startsWith("echo ")) {
                execution.setOutput(task.getCommand().replace("echo ", ""));
            } else {
                execution.setOutput("Invalid or unsafe command");
            }
            if (task.getTaskExecutions() == null) {
                task.setTaskExecutions(new java.util.ArrayList<>());
            }
            task.getTaskExecutions().add(execution);
            return taskRepository.save(task);
        } else {
            throw new RuntimeException("Task not found for id: " + id);
        }
    }
}
