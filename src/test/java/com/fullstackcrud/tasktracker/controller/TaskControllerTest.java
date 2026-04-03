package com.fullstackcrud.tasktracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fullstackcrud.tasktracker.config.SecurityConfig;
import com.fullstackcrud.tasktracker.dto.CategoryDto;
import com.fullstackcrud.tasktracker.dto.CreateTaskRequest;
import com.fullstackcrud.tasktracker.dto.PageResponse;
import com.fullstackcrud.tasktracker.dto.TaskDto;
import com.fullstackcrud.tasktracker.dto.UpdateTaskRequest;
import com.fullstackcrud.tasktracker.dto.UpdateTaskStatusRequest;
import com.fullstackcrud.tasktracker.dto.UserDto;
import com.fullstackcrud.tasktracker.entity.TaskPriority;
import com.fullstackcrud.tasktracker.entity.TaskStatus;
import com.fullstackcrud.tasktracker.security.CustomUserDetailsService;
import com.fullstackcrud.tasktracker.service.TaskService;
import java.time.LocalDate;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TaskController.class)
@Import({com.fullstackcrud.tasktracker.exception.GlobalExceptionHandler.class, SecurityConfig.class})
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskService taskService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void getTasksShouldReturnPage() throws Exception {
        TaskDto task = buildTaskDto();
        PageResponse<TaskDto> response = new PageResponse<>(Collections.singletonList(task), 0, 10, 1, 1);
        when(taskService.getTasks(any(), any())).thenReturn(response);

        mockMvc.perform(get("/api/tasks").with(user("alice@example.com").password("password123").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Plan sprint"))
                .andExpect(jsonPath("$.content[0].category.name").value("Planning"));
    }

    @Test
    void createTaskShouldReturnCreated() throws Exception {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("Plan sprint");
        request.setDescription("Prepare sprint board");
        request.setPriority(TaskPriority.HIGH);
        request.setStatus(TaskStatus.TODO);
        request.setDueDate(LocalDate.of(2026, 4, 5));
        request.setAssigneeId(1L);
        request.setCategoryId(3L);

        when(taskService.createTask(any(CreateTaskRequest.class), eq("alice@example.com"))).thenReturn(buildTaskDto());

        mockMvc.perform(post("/api/tasks")
                        .with(user("alice@example.com").password("password123").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.priority").value("HIGH"));
    }

    @Test
    void updateTaskShouldReturnUpdatedTask() throws Exception {
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setTitle("Plan sprint");
        request.setDescription("Prepare sprint board");
        request.setPriority(TaskPriority.MEDIUM);
        request.setStatus(TaskStatus.IN_PROGRESS);
        request.setDueDate(LocalDate.of(2026, 4, 5));
        request.setAssigneeId(1L);
        request.setCategoryId(3L);

        TaskDto updated = buildTaskDto();
        updated.setStatus(TaskStatus.IN_PROGRESS);
        when(taskService.updateTask(eq(1L), any(UpdateTaskRequest.class))).thenReturn(updated);

        mockMvc.perform(put("/api/tasks/1")
                        .with(user("alice@example.com").password("password123").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void patchStatusShouldReturnUpdatedTask() throws Exception {
        UpdateTaskStatusRequest request = new UpdateTaskStatusRequest();
        request.setStatus(TaskStatus.DONE);

        TaskDto updated = buildTaskDto();
        updated.setStatus(TaskStatus.DONE);
        when(taskService.updateTaskStatus(eq(1L), eq(TaskStatus.DONE))).thenReturn(updated);

        mockMvc.perform(patch("/api/tasks/1/status")
                        .with(user("alice@example.com").password("password123").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    private TaskDto buildTaskDto() {
        TaskDto dto = new TaskDto();
        dto.setId(1L);
        dto.setTitle("Plan sprint");
        dto.setDescription("Prepare sprint board");
        dto.setStatus(TaskStatus.TODO);
        dto.setPriority(TaskPriority.HIGH);
        dto.setDueDate(LocalDate.of(2026, 4, 5));
        dto.setCreator(new UserDto(9L, "Alice", "alice@example.com"));
        dto.setAssignee(new UserDto(1L, "Alice", "alice@example.com"));
        dto.setCategory(new CategoryDto(3L, "Planning", "Roadmap"));
        return dto;
    }
}
