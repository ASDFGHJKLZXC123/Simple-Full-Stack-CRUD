import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of } from 'rxjs';

import { TaskPriority } from '../../models/task-priority.enum';
import { TaskStatus } from '../../models/task-status.enum';
import { TaskService } from '../../services/task.service';
import { TaskFormComponent } from './task-form.component';

describe('TaskFormComponent', () => {
  let component: TaskFormComponent;
  let fixture: ComponentFixture<TaskFormComponent>;
  let taskServiceSpy: jasmine.SpyObj<TaskService>;

  beforeEach(async () => {
    taskServiceSpy = jasmine.createSpyObj('TaskService', ['getUsers', 'getCategories', 'getTask', 'createTask', 'updateTask']);
    taskServiceSpy.getUsers.and.returnValue(of([{ id: 2, name: 'Brian', email: 'brian@example.com' }]));
    taskServiceSpy.getCategories.and.returnValue(of([{ id: 1, name: 'Planning', description: 'Roadmap' }]));
    taskServiceSpy.getTask.and.returnValue(of({
      id: 5,
      title: 'Existing',
      description: 'Existing description',
      priority: TaskPriority.MEDIUM,
      status: TaskStatus.TODO,
      dueDate: '2026-04-10',
      creator: { id: 1, name: 'Alice', email: 'alice@example.com' },
      assignee: { id: 2, name: 'Brian', email: 'brian@example.com' },
      category: { id: 1, name: 'Planning', description: 'Roadmap' }
    } as any));
    taskServiceSpy.createTask.and.returnValue(of({} as any));
    taskServiceSpy.updateTask.and.returnValue(of({} as any));

    await TestBed.configureTestingModule({
      declarations: [TaskFormComponent],
      imports: [ReactiveFormsModule, HttpClientTestingModule, RouterTestingModule],
      providers: [
        { provide: TaskService, useValue: taskServiceSpy },
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              paramMap: {
                get: () => null
              }
            }
          }
        }
      ]
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(TaskFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create task form component', () => {
    expect(component).toBeTruthy();
  });

  it('should require title before save', () => {
    component.taskForm.patchValue({
      title: '',
      description: 'Desc',
      priority: TaskPriority.HIGH,
      status: TaskStatus.TODO,
      dueDate: '2026-04-10',
      assigneeId: 2,
      categoryId: 1
    });

    component.save();

    expect(taskServiceSpy.createTask).not.toHaveBeenCalled();
    expect(component.taskForm.invalid).toBeTruthy();
  });

  it('should call createTask with valid form values', () => {
    component.taskForm.patchValue({
      title: 'Build feature',
      description: 'Implement task form',
      priority: TaskPriority.HIGH,
      status: TaskStatus.IN_PROGRESS,
      dueDate: '2026-04-10',
      assigneeId: 2,
      categoryId: 1
    });

    component.save();

    expect(taskServiceSpy.createTask).toHaveBeenCalled();
  });
});
