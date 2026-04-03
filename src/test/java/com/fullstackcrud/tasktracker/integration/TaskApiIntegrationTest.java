package com.fullstackcrud.tasktracker.integration;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fullstackcrud.tasktracker.dto.CreateTaskRequest;
import com.fullstackcrud.tasktracker.entity.TaskPriority;
import com.fullstackcrud.tasktracker.entity.TaskStatus;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class TaskApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getTasksShouldReturnPagedResultsFromTestDatabase() throws Exception {
        mockMvc.perform(get("/api/tasks")
                        .with(httpBasic("alice@example.com", "password123"))
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").isNumber());
    }

    @Test
    void createTaskShouldPersistAndReturnCreatedTask() throws Exception {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("Integration test task");
        request.setDescription("Exercise the full request-response cycle.");
        request.setPriority(TaskPriority.HIGH);
        request.setStatus(TaskStatus.TODO);
        request.setDueDate(LocalDate.now().plusDays(7));
        request.setAssigneeId(2L);
        request.setCategoryId(1L);

        mockMvc.perform(post("/api/tasks")
                        .with(httpBasic("alice@example.com", "password123"))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Integration test task"))
                .andExpect(jsonPath("$.creator.email").value("alice@example.com"))
                .andExpect(jsonPath("$.category.name").value("Planning"));
    }

    @Test
    void createTaskShouldReturnBadRequestWhenTitleMissing() throws Exception {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setDescription("Missing title should fail validation.");
        request.setPriority(TaskPriority.MEDIUM);
        request.setStatus(TaskStatus.TODO);
        request.setDueDate(LocalDate.now().plusDays(3));
        request.setAssigneeId(2L);
        request.setCategoryId(1L);

        mockMvc.perform(post("/api/tasks")
                        .with(httpBasic("alice@example.com", "password123"))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }
}
