import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { TaskPriority } from '../../models/task-priority.enum';
import { Category, CreateTaskRequest, UpdateTaskRequest } from '../../models/task.model';
import { TaskStatus } from '../../models/task-status.enum';
import { User } from '../../models/user.model';
import { TaskService } from '../../services/task.service';

@Component({
  selector: 'app-task-form',
  templateUrl: './task-form.component.html',
  styleUrls: ['./task-form.component.scss']
})
export class TaskFormComponent implements OnInit {
  taskForm: FormGroup;
  users: User[] = [];
  categories: Category[] = [];
  statuses = Object.values(TaskStatus);
  priorities = Object.values(TaskPriority);
  taskId: number | null = null;
  error = '';

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private taskService: TaskService
  ) {
    this.taskForm = this.fb.group({
      title: ['', [Validators.required, Validators.maxLength(150)]],
      description: ['', [Validators.required, Validators.maxLength(500)]],
      priority: [TaskPriority.MEDIUM, Validators.required],
      status: [TaskStatus.TODO, Validators.required],
      dueDate: ['', Validators.required],
      assigneeId: ['', Validators.required],
      categoryId: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    this.taskId = id ? Number(id) : null;

    this.taskService.getUsers().subscribe(users => {
      this.users = users;
      if (!this.taskId && users.length > 0) {
        this.taskForm.patchValue({ assigneeId: users[0].id });
      }
    });

    this.taskService.getCategories().subscribe(categories => {
      this.categories = categories;
      if (!this.taskId && categories.length > 0) {
        this.taskForm.patchValue({ categoryId: categories[0].id });
      }
    });

    if (this.taskId) {
      this.taskService.getTask(this.taskId).subscribe(task => {
        this.taskForm.patchValue({
          title: task.title,
          description: task.description,
          priority: task.priority,
          status: task.status,
          dueDate: task.dueDate,
          assigneeId: task.assignee ? task.assignee.id : '',
          categoryId: task.category ? task.category.id : ''
        });
      });
    }
  }

  save(): void {
    this.error = '';
    if (this.taskForm.invalid) {
      this.taskForm.markAllAsTouched();
      return;
    }

    const formValue = this.taskForm.value;
    const payload: CreateTaskRequest = {
      title: formValue.title,
      description: formValue.description,
      priority: formValue.priority,
      status: formValue.status,
      dueDate: formValue.dueDate,
      assigneeId: Number(formValue.assigneeId),
      categoryId: Number(formValue.categoryId)
    };

    const request$ = this.taskId
      ? this.taskService.updateTask(this.taskId, payload as UpdateTaskRequest)
      : this.taskService.createTask(payload);

    request$.subscribe(() => this.router.navigate(['/tasks']), () => {
      this.error = 'Unable to save task.';
    });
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
