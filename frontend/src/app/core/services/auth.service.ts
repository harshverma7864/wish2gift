import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap, BehaviorSubject } from 'rxjs';
import { environment } from '@env/environment';

export interface User {
  id: string;
  email: string;
  firstName?: string;
  lastName?: string;
  displayName?: string;
  phone?: string;
}

export interface AuthResponseData {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: User;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  messageHindi?: string;
  data: T;
  error?: any;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly API_URL = `${environment.apiUrl}/auth`;
  private readonly TOKEN_KEY = 'giftwish_token';
  private readonly REFRESH_TOKEN_KEY = 'giftwish_refresh_token';
  private readonly USER_KEY = 'giftwish_user';
  
  private currentUser = new BehaviorSubject<User | null>(null);
  public currentUser$ = this.currentUser.asObservable();
  
  constructor(private http: HttpClient) {
    this.loadStoredUser();
  }
  
  private loadStoredUser(): void {
    const userJson = localStorage.getItem(this.USER_KEY);
    if (userJson && !this.isLoggedIn()) {
      this.logout();
    } else if (userJson) {
      try {
        this.currentUser.next(JSON.parse(userJson));
      } catch {
        this.logout();
      }
    }
  }
  
  login(email: string, password: string): Observable<ApiResponse<AuthResponseData>> {
    return this.http.post<ApiResponse<AuthResponseData>>(`${this.API_URL}/login`, { email, password })
      .pipe(
        tap(response => {
          if (response && response.data) {
            this.saveAuthData(response.data);
          }
        })
      );
  }
  
  register(firstName: string, lastName: string, email: string, password: string, phone?: string): Observable<ApiResponse<AuthResponseData>> {
    return this.http.post<ApiResponse<AuthResponseData>>(`${this.API_URL}/register`, {
      firstName,
      lastName,
      email,
      password,
      phone
    }).pipe(
      tap(response => {
        if (response && response.data) {
          this.saveAuthData(response.data);
        }
      })
    );
  }
  
  logout(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.REFRESH_TOKEN_KEY);
    localStorage.removeItem(this.USER_KEY);
    this.currentUser.next(null);
  }
  
  private saveAuthData(data: AuthResponseData): void {
    localStorage.setItem(this.TOKEN_KEY, data.accessToken);
    localStorage.setItem(this.REFRESH_TOKEN_KEY, data.refreshToken);
    localStorage.setItem(this.USER_KEY, JSON.stringify(data.user));
    this.currentUser.next(data.user);
  }
  
  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }
  
  getUserId(): string | null {
    return this.currentUser.value?.id || null;
  }
  
  getUserEmail(): string | null {
    return this.currentUser.value?.email || null;
  }
  
  isLoggedIn(): boolean {
    const token = this.getToken();
    if (!token) return false;
    try {
      const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
      return payload.exp * 1000 > Date.now();
    } catch {
      return false;
    }
  }

  /** Keeps the name shown in the navbar in step with profile edits. */
  updateUser(user: User): void {
    localStorage.setItem(this.USER_KEY, JSON.stringify(user));
    this.currentUser.next(user);
  }
  
  getUser(): User | null {
    return this.currentUser.value;
  }
  
  // Alias for getUser - for components that use getCurrentUser
  getCurrentUser(): User | null {
    return this.currentUser.value;
  }
}
