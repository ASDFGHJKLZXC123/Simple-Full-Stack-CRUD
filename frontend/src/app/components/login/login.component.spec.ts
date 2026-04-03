import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterTestingModule } from '@angular/router/testing';
import { of } from 'rxjs';

import { AuthService } from '../../services/auth.service';
import { LoginComponent } from './login.component';

describe('LoginComponent', () => {
  let component: LoginComponent;
  let fixture: ComponentFixture<LoginComponent>;
  let authServiceSpy: jasmine.SpyObj<AuthService>;

  beforeEach(async () => {
    authServiceSpy = jasmine.createSpyObj('AuthService', ['login', 'register']);
    authServiceSpy.login.and.returnValue(of({ id: 1, name: 'Alice', email: 'alice@example.com' }));
    authServiceSpy.register.and.returnValue(of({ id: 1, name: 'Alice', email: 'alice@example.com' }));

    await TestBed.configureTestingModule({
      declarations: [LoginComponent],
      imports: [ReactiveFormsModule, HttpClientTestingModule, RouterTestingModule],
      providers: [
        { provide: AuthService, useValue: authServiceSpy }
      ]
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create login component', () => {
    expect(component).toBeTruthy();
  });

  it('should not submit login when form is invalid', () => {
    component.loginForm.patchValue({
      email: '',
      password: ''
    });

    component.login();

    expect(authServiceSpy.login).not.toHaveBeenCalled();
    expect(component.loginForm.invalid).toBeTruthy();
  });

  it('should call login service when form is valid', () => {
    component.loginForm.patchValue({
      email: 'alice@example.com',
      password: 'password123'
    });

    component.login();

    expect(authServiceSpy.login).toHaveBeenCalledWith('alice@example.com', 'password123');
  });
});
