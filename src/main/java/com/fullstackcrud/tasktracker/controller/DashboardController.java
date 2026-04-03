package com.fullstackcrud.tasktracker.controller;

import com.fullstackcrud.tasktracker.dto.DashboardSummaryDto;
import com.fullstackcrud.tasktracker.service.TaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@Api(tags = "Dashboard")
public class DashboardController {

    private final TaskService taskService;

    public DashboardController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/summary")
    @ApiOperation("Get dashboard summary counts")
    public DashboardSummaryDto getSummary(Authentication authentication) {
        return taskService.getDashboardSummary(authentication.getName());
    }
}
