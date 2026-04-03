package com.fullstackcrud.tasktracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fullstackcrud.tasktracker.dto.CreateTaskRequest;
import com.fullstackcrud.tasktracker.dto.TaskDto;
import com.fullstackcrud.tasktracker.dto.UpdateTaskRequest;
import com.fullstackcrud.tasktracker.entity.Category;
import com.fullstackcrud.tasktracker.entity.Task;
import com.fullstackcrud.tasktracker.entity.TaskPriority;
import com.fullstackcrud.tasktracker.entity.TaskStatus;
import com.fullstackcrud.tasktracker.entity.User;
import com.fullstackcrud.tasktracker.exception.ResourceNotFoundException;
import com.fullstackcrud.tasktracker.repository.CategoryRepository;
import com.fullstackcrud.tasktracker.repository.TaskRepository;
import com.fullstackcrud.tasktracker.repository.UserRepository;
import com.fullstackcrud.tasktracker.service.impl.TaskServiceImpl;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private User creator;
    private User assignee;
    private Category category;

    @BeforeEach
    void setUp() {
        creator = new User(1L, "Alice", "alice@example.com", "hash");
        assignee = new User(2L, "Brian", "brian@example.com", "hash");
        category = new Category(7L, "Engineering", "Delivery work");
    }

    @Test
    void createTaskShouldAssignCreatorAssigneeAndCategory() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("Write tests");
        request.setDescription("Add service tests");
        request.setPriority(TaskPriority.HIGH);
        request.setStatus(TaskStatus.TODO);
        request.setAssigneeId(2L);
        request.setCategoryId(7L);
        request.setDueDate(LocalDate.now().plusDays(2));

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(creator));
        when(userRepository.findById(2L)).thenReturn(Optional.of(assignee));
        when(categoryRepository.findById(7L)).thenReturn(Optional.of(category));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.setId(99L);
            return task;
        });

        TaskDto response = taskService.createTask(request, "alice@example.com");

        assertEquals(99L, response.getId());
        assertEquals("Write tests", response.getTitle());
        assertEquals("Alice", response.getCreator().getName());
        assertEquals("Brian", response.getAssignee().getName());
        assertEquals("Engineering", response.getCategory().getName());
    }

    @Test
    void createTaskShouldFailWhenCategoryMissing() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("Write tests");
        request.setDescription("Add service tests");
        request.setPriority(TaskPriority.HIGH);
        request.setStatus(TaskStatus.TODO);
        request.setAssigneeId(2L);
        request.setCategoryId(44L);

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(creator));
        when(userRepository.findById(2L)).thenReturn(Optional.of(assignee));
        when(categoryRepository.findById(44L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.createTask(request, "alice@example.com"));
    }

    @Test
    void updateTaskShouldApplyAllEditableFields() {
        Task existing = new Task();
        existing.setId(5L);
        existing.setTitle("Old");
        existing.setDescription("Old description");
        existing.setPriority(TaskPriority.LOW);
        existing.setStatus(TaskStatus.TODO);
        existing.setCreator(creator);
        existing.setAssignee(creator);
        existing.setCategory(category);

        Category qa = new Category(8L, "QA", "Testing");
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setTitle("New title");
        request.setDescription("New description");
        request.setPriority(TaskPriority.HIGH);
        request.setStatus(TaskStatus.IN_PROGRESS);
        request.setDueDate(LocalDate.now().plusDays(4));
        request.setAssigneeId(2L);
        request.setCategoryId(8L);

        when(taskRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(userRepository.findById(2L)).thenReturn(Optional.of(assignee));
        when(categoryRepository.findById(8L)).thenReturn(Optional.of(qa));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskDto result = taskService.updateTask(5L, request);

        assertEquals("New title", result.getTitle());
        assertEquals(TaskStatus.IN_PROGRESS, result.getStatus());
        assertEquals(TaskPriority.HIGH, result.getPriority());
        assertEquals("Brian", result.getAssignee().getName());
        assertEquals("QA", result.getCategory().getName());
    }

    @Test
    void deleteTaskShouldRemoveExistingTask() {
        Task existing = new Task();
        existing.setId(6L);

        when(taskRepository.findById(6L)).thenReturn(Optional.of(existing));

        taskService.deleteTask(6L);

        verify(taskRepository).delete(eq(existing));
    }
}
