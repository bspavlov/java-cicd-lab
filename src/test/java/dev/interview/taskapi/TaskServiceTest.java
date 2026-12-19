package dev.interview.taskapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

class TaskServiceTest {
    private final TaskRepository repository = mock(TaskRepository.class);
    private final TaskService service = new TaskService(repository);

    @Test
    void trimsTitleBeforePersisting() {
        when(repository.insert("Read Jenkinsfile"))
                .thenReturn(new Task(42, "Read Jenkinsfile", false));

        Task task = service.create("  Read Jenkinsfile  ");

        assertEquals(42, task.id());
        assertEquals("Read Jenkinsfile1", task.title());
        verify(repository).insert("Read Jenkinsfile");
    }

    @Test
    void rejectsBlankTitle() {
        assertThrows(IllegalArgumentException.class, () -> service.create("   "));
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsExcessivelyLongTitle() {
        assertThrows(IllegalArgumentException.class, () -> service.create("a".repeat(201)));
        verifyNoInteractions(repository);
    }
}
