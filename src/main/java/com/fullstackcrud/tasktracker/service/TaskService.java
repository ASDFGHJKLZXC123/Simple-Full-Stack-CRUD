package com.fullstackcrud.tasktracker.service;

import com.fullstackcrud.tasktracker.dto.CreateTaskRequest;
import com.fullstackcrud.tasktracker.dto.DashboardSummaryDto;
import com.fullstackcrud.tasktracker.dto.PageResponse;
import com.fullstackcrud.tasktracker.dto.TaskDto;
import com.fullstackcrud.tasktracker.dto.TaskSearchCriteria;
import com.fullstackcrud.tasktracker.dto.UpdateTaskRequest;
import com.fullstackcrud.tasktracker.entity.TaskStatus;
import org.springframework.data.domain.Pageable;

public interface TaskService {

    PageResponse<TaskDto> getTasks(TaskSearchCriteria criteria, Pageable pageable, String currentUserEmail);

    TaskDto getTaskById(Long id);

    TaskDto createTask(CreateTaskRequest request, String currentUserEmail);

    TaskDto updateTask(Long id, UpdateTaskRequest request);

    TaskDto updateTaskStatus(Long id, TaskStatus status);

    void deleteTask(Long id);

    DashboardSummaryDto getDashboardSummary(String currentUserEmail);
}
