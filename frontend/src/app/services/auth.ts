import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, of, throwError, tap } from 'rxjs';

export interface UserProfile {
  username: string;
  fullName: string;
  email: string;
  phone: string;
}

export interface UpdateProfilePayload {
  fullName: string;
  email: string;
  phone: string;
  newPassword?: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = '/api/auth';
  private readonly profileStoragePrefix = 'userProfile:';
  private readonly mockUsers = new Map<string, string>([
    ['jose', 'test123'],
    ['leon', 'test123'],
    ['jacob', 'test123'],
    ['nathaly', 'test123']
  ]);

  constructor(private http: HttpClient) {}

  register(username: string, fullName: string, email: string, password: string, phone: string): Observable<any> {
    const normalizedUsername = username.trim().toLowerCase();

    return this.http.post(`${this.apiUrl}/register`, { username, fullName, email, password, phone }, { responseType: 'text' }).pipe(
      tap(() => {
        this.storeProfile({
          username: normalizedUsername,
          fullName,
          email,
          phone
        });
      })
    );
  }

  login(username: string, password: string): Observable<string> {
    const normalizedUsername = username.trim().toLowerCase();

    return this.http.post(`${this.apiUrl}/login`, { username, password }, { responseType: 'text' }).pipe(
      catchError((error) => {
        if (this.canUseMockLogin(error) && this.isValidMockUser(normalizedUsername, password)) {
          return of(this.buildMockToken(normalizedUsername));
        }

        return throwError(() => error);
      })
    );
  }

  private canUseMockLogin(error: any): boolean {
    return error?.status === 0 || error?.status === 404 || error?.status >= 500;
  }

  private isValidMockUser(username: string, password: string): boolean {
    const expectedPassword = this.mockUsers.get(username);
    return expectedPassword !== undefined && password === expectedPassword;
  }

  private buildMockToken(username: string): string {
    return `mock-token-${username}`;
  }

  getProfile(username: string): Observable<UserProfile> {
    const normalizedUsername = username.trim().toLowerCase();
    const stored = localStorage.getItem(`${this.profileStoragePrefix}${normalizedUsername}`);

    if (stored) {
      return of(JSON.parse(stored) as UserProfile);
    }

    const fallbackProfile: UserProfile = {
      username: normalizedUsername,
      fullName: '',
      email: `${normalizedUsername}@example.com`,
      phone: ''
    };
    return of(fallbackProfile);
  }

  updateProfile(username: string, payload: UpdateProfilePayload): Observable<UserProfile> {
    const normalizedUsername = username.trim().toLowerCase();
    const nextProfile: UserProfile = {
      username: normalizedUsername,
      fullName: payload.fullName,
      email: payload.email,
      phone: payload.phone
    };

    this.storeProfile(nextProfile);

    if (payload.newPassword) {
      this.mockUsers.set(normalizedUsername, payload.newPassword);
    }

    return of(nextProfile);
  }

  private storeProfile(profile: UserProfile): void {
    localStorage.setItem(`${this.profileStoragePrefix}${profile.username}`, JSON.stringify(profile));
  }

  saveSession(token: string, username: string) {
    const normalizedUsername = username.trim().toLowerCase();
    localStorage.setItem('token', token);
    localStorage.setItem('isLoggedIn', 'true');
    localStorage.setItem('userEmail', normalizedUsername);
    localStorage.setItem('userUsername', normalizedUsername);
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('isLoggedIn');
    localStorage.removeItem('userEmail');
    localStorage.removeItem('userUsername');
  }

  isLoggedIn(): boolean {
    return localStorage.getItem('isLoggedIn') === 'true';
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }
}

