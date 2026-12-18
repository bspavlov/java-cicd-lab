package dev.interview.taskapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers
class TaskRepositoryIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    TaskRepository repository;

    @Test
    void liquibaseCreatesTableAndJdbcRepositoryWorks() {
        Task created = repository.insert("Integration test");
        assertTrue(created.id() > 0);
        assertFalse(created.completed());

        Task completed = repository.markCompleted(created.id()).orElseThrow();
        assertTrue(completed.completed());
        assertEquals("Integration test", completed.title());
        assertEquals(created.id(), repository.findById(created.id()).orElseThrow().id());
    }
}
