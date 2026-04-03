import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { Router } from '@angular/router';

import { TaskPriority } from '../../models/task-priority.enum';
import { Category, Task, TaskPage, TaskQuery } from '../../models/task.model';
import { TaskStatus } from '../../models/task-status.enum';
import { User } from '../../models/user.model';
import { TaskService } from '../../services/task.service';

@Component({
  selector: 'app-task-list',
  templateUrl: './task-list.component.html',
  styleUrls: ['./task-list.component.scss']
})
export class TaskListComponent implements OnInit {
  tasks: Task[] = [];
  users: User[] = [];
  categories: Category[] = [];
  filterForm: FormGroup;
  loading = false;
  error = '';
  statuses = Object.values(TaskStatus);
  priorities = Object.values(TaskPriority);
  taskPage: TaskPage = { content: [], page: 0, size: 8, totalElements: 0, totalPages: 0 };

  constructor(private fb: FormBuilder, private taskService: TaskService, private router: Router) {
    this.filterForm = this.fb.group({
      search: [''],
      status: [''],
      priority: [''],
      assigneeId: [''],
      categoryId: [''],
      dueDateFrom: [''],
      dueDateTo: [''],
      sort: ['createdAt,desc']
    });
  }

  ngOnInit(): void {
    this.taskService.getUsers().subscribe(users => this.users = users);
    this.taskService.getCategories().subscribe(categories => this.categories = categories);
    this.fetchTasks(0);
  }

  fetchTasks(page: number): void {
    if (page < 0) {
      page = 0;
    }
    if (this.taskPage.totalPages > 0 && page >= this.taskPage.totalPages) {
      page = this.taskPage.totalPages - 1;
    }

    this.loading = true;
    this.error = '';
    const raw = this.filterForm.value;
    const query: TaskQuery = {
      page: page,
      size: this.taskPage.size,
      sort: raw.sort,
      status: raw.status,
      priority: raw.priority,
      assigneeId: raw.assigneeId,
      categoryId: raw.categoryId,
      dueDateFrom: raw.dueDateFrom,
      dueDateTo: raw.dueDateTo,
      search: raw.search
    };

    this.taskService.getTasks(query).subscribe(pageResponse => {
      this.taskPage = pageResponse;
      this.tasks = pageResponse.content;
      this.loading = false;
    }, () => {
      this.error = 'Unable to load tasks.';
      this.loading = false;
    });
  }

  applyFilters(): void {
    this.fetchTasks(0);
  }

  resetFilters(): void {
    this.filterForm.reset({
      search: '',
      status: '',
      priority: '',
      assigneeId: '',
      categoryId: '',
      dueDateFrom: '',
      dueDateTo: '',
      sort: 'createdAt,desc'
    });
    this.fetchTasks(0);
  }

  editTask(taskId: number): void {
    this.router.navigate(['/tasks', taskId, 'edit']);
  }

  removeTask(taskId: number): void {
    this.taskService.deleteTask(taskId).subscribe(() => this.fetchTasks(this.taskPage.page));
  }

  moveTask(task: Task, status: TaskStatus): void {
    if (task.status === status) {
      return;
    }
    this.taskService.updateTaskStatus(task.id, status).subscribe(() => this.fetchTasks(this.taskPage.page));
  }

  pageRange(): number[] {
    const pages: number[] = [];
    for (let i = 0; i < this.taskPage.totalPages; i += 1) {
      pages.push(i);
    }
    return pages;
  }

  statusLabel(status: TaskStatus): string {
    switch (status) {
      case TaskStatus.TODO:
        return 'To Do';
      case TaskStatus.IN_PROGRESS:
        return 'In Progress';
      case TaskStatus.DONE:
        return 'Done';
      default:
        return status;
    }
  }
}
