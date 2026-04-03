package com.fullstackcrud.tasktracker.controller;

import com.fullstackcrud.tasktracker.dto.CreateTaskRequest;
import com.fullstackcrud.tasktracker.dto.PageResponse;
import com.fullstackcrud.tasktracker.dto.TaskDto;
import com.fullstackcrud.tasktracker.dto.TaskSearchCriteria;
import com.fullstackcrud.tasktracker.dto.UpdateTaskRequest;
import com.fullstackcrud.tasktracker.dto.UpdateTaskStatusRequest;
import com.fullstackcrud.tasktracker.service.TaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import javax.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
@Api(tags = "Tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    @ApiOperation("List tasks with filtering, sorting, and pagination")
    public PageResponse<TaskDto> getTasks(
            TaskSearchCriteria criteria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String[] sort,
            Authentication authentication
    ) {
        Pageable pageable = PageRequest.of(page, size, parseSort(sort));
        return taskService.getTasks(criteria, pageable, authentication.getName());
    }

    @GetMapping("/{id}")
    @ApiOperation("Get a single task")
    public TaskDto getTask(@PathVariable Long id) {
        return taskService.getTaskById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @ApiOperation("Create a new task")
    public TaskDto createTask(@Valid @RequestBody CreateTaskRequest request, Authentication authentication) {
        return taskService.createTask(request, authentication.getName());
    }

    @PutMapping("/{id}")
    @ApiOperation("Update a task")
    public TaskDto updateTask(@PathVariable Long id, @Valid @RequestBody UpdateTaskRequest request) {
        return taskService.updateTask(id, request);
    }

    @PatchMapping("/{id}/status")
    @ApiOperation("Update task status")
    public TaskDto updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateTaskStatusRequest request) {
        return taskService.updateTaskStatus(id, request.getStatus());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @ApiOperation("Delete a task")
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }

    private Sort parseSort(String[] sort) {
        String property = "createdAt";
        Sort.Direction direction = Sort.Direction.DESC;
        if (sort.length > 0 && sort[0] != null && !sort[0].trim().isEmpty()) {
            String[] tokens = sort[0].split(",");
            property = tokens[0];
            if (tokens.length > 1) {
                direction = Sort.Direction.fromString(tokens[1]);
            }
        }
        return Sort.by(direction, property);
    }
}
