import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { CreateTaskRequest, DashboardSummary, Task, TaskPage, TaskQuery, UpdateTaskRequest } from '../models/task.model';
import { TaskStatus } from '../models/task-status.enum';
import { User } from '../models/user.model';
import { Category } from '../models/task.model';

@Injectable({
  providedIn: 'root'
})
export class TaskService {
  private readonly apiBaseUrl = environment.apiBaseUrl;

  constructor(private http: HttpClient) {}

  getTasks(query: TaskQuery): Observable<TaskPage> {
    let params = new HttpParams()
      .set('page', String(query.page))
      .set('size', String(query.size))
      .set('sort', query.sort);

    if (query.status) {
      params = params.set('status', query.status);
    }
    if (query.priority) {
      params = params.set('priority', query.priority);
    }
    if (query.assigneeId) {
      params = params.set('assigneeId', String(query.assigneeId));
    }
    if (query.categoryId) {
      params = params.set('categoryId', String(query.categoryId));
    }
    if (query.dueDateFrom) {
      params = params.set('dueDateFrom', query.dueDateFrom);
    }
    if (query.dueDateTo) {
      params = params.set('dueDateTo', query.dueDateTo);
    }
    if (query.search) {
      params = params.set('search', query.search);
    }

    return this.http.get<TaskPage>(`${this.apiBaseUrl}/tasks`, { params: params });
  }

  getTask(taskId: number): Observable<Task> {
    return this.http.get<Task>(`${this.apiBaseUrl}/tasks/${taskId}`);
  }

  createTask(task: CreateTaskRequest): Observable<Task> {
    return this.http.post<Task>(`${this.apiBaseUrl}/tasks`, task);
  }

  updateTask(taskId: number, task: UpdateTaskRequest): Observable<Task> {
    return this.http.put<Task>(`${this.apiBaseUrl}/tasks/${taskId}`, task);
  }

  updateTaskStatus(taskId: number, status: TaskStatus): Observable<Task> {
    return this.http.patch<Task>(`${this.apiBaseUrl}/tasks/${taskId}/status`, { status: status });
  }

  deleteTask(taskId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiBaseUrl}/tasks/${taskId}`);
  }

  getUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${this.apiBaseUrl}/users`);
  }

  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.apiBaseUrl}/categories`);
  }

  getDashboardSummary(): Observable<DashboardSummary> {
    return this.http.get<DashboardSummary>(`${this.apiBaseUrl}/dashboard/summary`);
  }
}
