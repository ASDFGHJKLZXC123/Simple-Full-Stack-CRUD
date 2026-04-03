import { TaskPriority } from './task-priority.enum';
import { TaskStatus } from './task-status.enum';
import { User } from './user.model';

export interface Category {
  id: number;
  name: string;
  description: string;
}

export interface Task {
  id: number;
  title: string;
  description: string;
  status: TaskStatus;
  priority: TaskPriority;
  dueDate: string;
  creator: User;
  assignee: User;
  category: Category;
  createdAt?: string;
  updatedAt?: string;
}

export interface CreateTaskRequest {
  title: string;
  description: string;
  status: TaskStatus;
  priority: TaskPriority;
  dueDate: string;
  assigneeId: number;
  categoryId: number;
}

export interface UpdateTaskRequest extends CreateTaskRequest {}

export interface TaskPage {
  content: Task[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface TaskQuery {
  page: number;
  size: number;
  sort: string;
  status?: TaskStatus | '';
  priority?: TaskPriority | '';
  assigneeId?: number | '';
  categoryId?: number | '';
  dueDateFrom?: string;
  dueDateTo?: string;
  search?: string;
}

export interface DashboardSummary {
  totalTasks: number;
  todoTasks: number;
  inProgressTasks: number;
  completedTasks: number;
  overdueTasks: number;
  tasksByPriority: { [key: string]: number };
  tasksByCategory: { [key: string]: number };
}
