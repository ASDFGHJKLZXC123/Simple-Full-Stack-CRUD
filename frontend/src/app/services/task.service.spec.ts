import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { environment } from '../../environments/environment';
import { TaskPriority } from '../models/task-priority.enum';
import { TaskStatus } from '../models/task-status.enum';
import { TaskService } from './task.service';

describe('TaskService', () => {
  let service: TaskService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule]
    });
    service = TestBed.get(TaskService);
    httpMock = TestBed.get(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should fetch tasks with paging and filters', () => {
    service.getTasks({
      page: 0,
      size: 8,
      sort: 'dueDate,asc',
      status: TaskStatus.DONE,
      priority: TaskPriority.HIGH,
      assigneeId: 2,
      categoryId: 5,
      search: 'demo'
    }).subscribe();

    const request = httpMock.expectOne(req =>
      req.url === `${environment.apiBaseUrl}/tasks`
      && req.params.get('status') === 'DONE'
      && req.params.get('priority') === 'HIGH'
      && req.params.get('assigneeId') === '2'
      && req.params.get('categoryId') === '5'
      && req.params.get('search') === 'demo'
      && req.params.get('sort') === 'dueDate,asc'
    );
    expect(request.request.method).toBe('GET');
    request.flush({ content: [], page: 0, size: 8, totalElements: 0, totalPages: 0 });
  });
});
