package dev.interview.taskapi;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class TaskRepository {
    private static final RowMapper<Task> ROW_MAPPER = (rs, rowNum) ->
            new Task(rs.getLong("id"), rs.getString("title"), rs.getBoolean("completed"));

    private final JdbcTemplate jdbc;

    public TaskRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Task> findAll() {
        return jdbc.query("SELECT id, title, completed FROM tasks ORDER BY id", ROW_MAPPER);
    }

    public Optional<Task> findById(long id) {
        return jdbc.query("SELECT id, title, completed FROM tasks WHERE id = ?", ROW_MAPPER, id)
                .stream().findFirst();
    }

    public Task insert(String title) {
        // PostgreSQL RETURNING allows us to retrieve the database-generated ID.
        Long id = jdbc.queryForObject(
                "INSERT INTO tasks (title, completed) VALUES (?, FALSE) RETURNING id", Long.class, title);
        if (id == null) {
            throw new IllegalStateException("Database did not return task ID");
        }
        return new Task(id, title, false);
    }

    public Optional<Task> markCompleted(long id) {
        int count = jdbc.update("UPDATE tasks SET completed = TRUE WHERE id = ?", id);
        return count == 0 ? Optional.empty() : findById(id);
    }
}
