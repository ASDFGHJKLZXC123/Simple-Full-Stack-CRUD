import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { tap } from 'rxjs/operators';

import { environment } from '../../environments/environment';
import { AuthUser, RegisterRequest } from '../models/auth.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly apiBaseUrl = environment.apiBaseUrl;
  private readonly authStorageKey = 'taskTrackerAuth';
  private readonly currentUserSubject = new BehaviorSubject<AuthUser | null>(null);
  readonly currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient) {}

  register(payload: RegisterRequest): Observable<AuthUser> {
    return this.http.post<AuthUser>(`${this.apiBaseUrl}/auth/register`, payload);
  }

  login(email: string, password: string): Observable<AuthUser> {
    const headers = new HttpHeaders({
      Authorization: `Basic ${btoa(`${email}:${password}`)}`
    });

    return this.http.get<AuthUser>(`${this.apiBaseUrl}/auth/me`, { headers: headers }).pipe(
      tap(user => {
        this.storeCredentials(email, password);
        this.currentUserSubject.next(user);
      })
    );
  }

  getCurrentUser(): Observable<AuthUser> {
    return this.http.get<AuthUser>(`${this.apiBaseUrl}/auth/me`).pipe(
      tap(user => this.currentUserSubject.next(user))
    );
  }

  storeCredentials(email: string, password: string): void {
    localStorage.setItem(this.authStorageKey, btoa(`${email}:${password}`));
  }

  logout(): void {
    localStorage.removeItem(this.authStorageKey);
    this.currentUserSubject.next(null);
  }

  getAuthorizationHeader(): string | null {
    const token = localStorage.getItem(this.authStorageKey);
    return token ? `Basic ${token}` : null;
  }

  isAuthenticated(): boolean {
    return !!localStorage.getItem(this.authStorageKey);
  }

  getCurrentUserSnapshot(): AuthUser | null {
    return this.currentUserSubject.value;
  }
}
