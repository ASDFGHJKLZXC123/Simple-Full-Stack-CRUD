package com.fullstackcrud.tasktracker.service.impl;

import com.fullstackcrud.tasktracker.dto.CategoryDto;
import com.fullstackcrud.tasktracker.dto.CreateTaskRequest;
import com.fullstackcrud.tasktracker.dto.DashboardSummaryDto;
import com.fullstackcrud.tasktracker.dto.PageResponse;
import com.fullstackcrud.tasktracker.dto.TaskDto;
import com.fullstackcrud.tasktracker.dto.TaskSearchCriteria;
import com.fullstackcrud.tasktracker.dto.UpdateTaskRequest;
import com.fullstackcrud.tasktracker.dto.UserDto;
import com.fullstackcrud.tasktracker.entity.Category;
import com.fullstackcrud.tasktracker.entity.Task;
import com.fullstackcrud.tasktracker.entity.TaskStatus;
import com.fullstackcrud.tasktracker.entity.User;
import com.fullstackcrud.tasktracker.exception.ResourceNotFoundException;
import com.fullstackcrud.tasktracker.repository.CategoryRepository;
import com.fullstackcrud.tasktracker.repository.TaskRepository;
import com.fullstackcrud.tasktracker.repository.TaskSpecifications;
import com.fullstackcrud.tasktracker.repository.UserRepository;
import com.fullstackcrud.tasktracker.service.TaskService;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public TaskServiceImpl(TaskRepository taskRepository, UserRepository userRepository, CategoryRepository categoryRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TaskDto> getTasks(TaskSearchCriteria criteria, Pageable pageable, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for email " + currentUserEmail));
        criteria.setCreatorId(currentUser.getId());
        Page<Task> page = taskRepository.findAll(TaskSpecifications.withCriteria(criteria), pageable);
        return new PageResponse<>(
                page.getContent().stream().map(this::toDto).collect(Collectors.toList()),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public TaskDto getTaskById(Long id) {
        return toDto(findTask(id));
    }

    @Override
    public TaskDto createTask(CreateTaskRequest request, String currentUserEmail) {
        User creator = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Creator not found for email " + currentUserEmail));
        User assignee = findUser(request.getAssigneeId(), "Assignee");
        Category category = findCategory(request.getCategoryId());

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setStatus(request.getStatus());
        task.setDueDate(request.getDueDate());
        task.setCreator(creator);
        task.setAssignee(assignee);
        task.setCategory(category);

        return toDto(taskRepository.save(task));
    }

    @Override
    public TaskDto updateTask(Long id, UpdateTaskRequest request) {
        Task task = findTask(id);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setStatus(request.getStatus());
        task.setDueDate(request.getDueDate());
        task.setAssignee(findUser(request.getAssigneeId(), "Assignee"));
        task.setCategory(findCategory(request.getCategoryId()));
        return toDto(taskRepository.save(task));
    }

    @Override
    public TaskDto updateTaskStatus(Long id, TaskStatus status) {
        Task task = findTask(id);
        task.setStatus(status);
        return toDto(taskRepository.save(task));
    }

    @Override
    public void deleteTask(Long id) {
        Task task = findTask(id);
        taskRepository.delete(task);
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryDto getDashboardSummary(String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for email " + currentUserEmail));
        TaskSearchCriteria criteria = new TaskSearchCriteria();
        criteria.setCreatorId(currentUser.getId());
        List<Task> tasks = taskRepository.findAll(TaskSpecifications.withCriteria(criteria));
        DashboardSummaryDto summary = new DashboardSummaryDto();
        summary.setTotalTasks(tasks.size());
        summary.setTodoTasks(countByStatus(tasks, TaskStatus.TODO));
        summary.setInProgressTasks(countByStatus(tasks, TaskStatus.IN_PROGRESS));
        summary.setCompletedTasks(countByStatus(tasks, TaskStatus.DONE));
        summary.setOverdueTasks(tasks.stream()
                .filter(task -> task.getDueDate() != null)
                .filter(task -> task.getDueDate().isBefore(LocalDate.now()))
                .filter(task -> task.getStatus() != TaskStatus.DONE)
                .count());
        summary.setTasksByPriority(tasks.stream()
                .collect(Collectors.groupingBy(task -> task.getPriority().name(), LinkedHashMap::new, Collectors.counting())));
        summary.setTasksByCategory(tasks.stream()
                .collect(Collectors.groupingBy(task -> task.getCategory() != null ? task.getCategory().getName() : "Uncategorized",
                        LinkedHashMap::new,
                        Collectors.counting())));
        return summary;
    }

    private long countByStatus(List<Task> tasks, TaskStatus status) {
        return tasks.stream().filter(task -> task.getStatus() == status).count();
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id " + id));
    }

    private User findUser(Long id, String label) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(label + " not found with id " + id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + id));
    }

    private TaskDto toDto(Task task) {
        TaskDto dto = new TaskDto();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());
        dto.setPriority(task.getPriority());
        dto.setDueDate(task.getDueDate());
        dto.setCreatedAt(task.getCreatedAt());
        dto.setUpdatedAt(task.getUpdatedAt());
        dto.setCreator(toUserDto(task.getCreator()));
        dto.setAssignee(toUserDto(task.getAssignee()));
        if (task.getCategory() != null) {
            dto.setCategory(new CategoryDto(task.getCategory().getId(), task.getCategory().getName(), task.getCategory().getDescription()));
        }
        return dto;
    }

    private UserDto toUserDto(User user) {
        if (user == null) {
            return null;
        }
        return new UserDto(user.getId(), user.getName(), user.getEmail());
    }
}
