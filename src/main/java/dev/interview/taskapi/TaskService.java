package dev.interview.taskapi;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task create(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be blank");
        }
        String normalized = title.strip();
        if (normalized.length() > 200) {
            throw new IllegalArgumentException("Title must be at most 200 characters");
        }
        return repository.insert(normalized);
    }

    public List<Task> list() {
        return repository.findAll();
    }

    public Optional<Task> complete(long id) {
        return repository.markCompleted(id);
    }
}
