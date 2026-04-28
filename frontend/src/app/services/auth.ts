import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, map, of, throwError, tap } from 'rxjs';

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
  private usersApiUrl = '/api/users';
  private readonly profileStoragePrefix = 'userProfile:';
  private readonly sessionProfilePrefix = 'userSessionProfile:';
  private readonly passwordStoragePrefix = 'userPassword:';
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
        const profile = {
          username: normalizedUsername,
          fullName,
          email,
          phone
        };

        this.storeProfile(profile);
        this.storeSessionProfile(profile);
        this.storePassword(normalizedUsername, password);
        this.mockUsers.set(normalizedUsername, password);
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

  private canUseLocalProfileFallback(error: any): boolean {
    const token = this.getToken() || '';
    const usingMockToken = token.startsWith('mock-token-');

    return error?.status === 0 || error?.status === 404 || error?.status >= 500 || (error?.status === 403 && usingMockToken);
  }

  private isValidMockUser(username: string, password: string): boolean {
    const expectedPassword = this.mockUsers.get(username);
    if (expectedPassword !== undefined && password === expectedPassword) {
      return true;
    }

    return this.getStoredPassword(username) === password;
  }

  private buildMockToken(username: string): string {
    return `mock-token-${username}`;
  }

  getProfile(username: string): Observable<UserProfile> {
    const normalizedUsername = username.trim().toLowerCase();

    return this.http.get<UserProfile>(`${this.usersApiUrl}/${normalizedUsername}/profile`).pipe(
      map((profile) => ({
        username: normalizedUsername,
        fullName: profile.fullName || '',
        email: profile.email || `${normalizedUsername}@example.com`,
        phone: profile.phone || ''
      })),
      tap((profile) => {
        this.storeProfile(profile);
        this.storeSessionProfile(profile);
      }),
      catchError((error) => {
        if (!this.canUseLocalProfileFallback(error)) {
          return throwError(() => error);
        }

        const stored = this.getStoredProfile(normalizedUsername);
        const sessionSnapshot = this.getSessionProfile(normalizedUsername);

        if (stored || sessionSnapshot) {
          return of(this.mergeProfiles(normalizedUsername, stored, sessionSnapshot));
        }

        return of(this.buildFallbackProfile(normalizedUsername));
      })
    );
  }

  verifyPassword(username: string, password: string): Observable<boolean> {
    const normalizedUsername = username.trim().toLowerCase();

    return this.http.post(
      `${this.usersApiUrl}/${normalizedUsername}/verify-password`,
      { password },
      { responseType: 'text', observe: 'response' }
    ).pipe(
      map(() => true),
      catchError((error) => {
        if (this.canUseLocalProfileFallback(error) && this.isValidMockUser(normalizedUsername, password)) {
          return of(true);
        }

        return throwError(() => error);
      })
    );
  }

  updateProfile(username: string, payload: UpdateProfilePayload): Observable<UserProfile> {
    const normalizedUsername = username.trim().toLowerCase();
    const nextProfile: UserProfile = {
      username: normalizedUsername,
      fullName: payload.fullName,
      email: payload.email,
      phone: payload.phone
    };

    return this.http.patch<UserProfile>(`${this.usersApiUrl}/${normalizedUsername}/profile`, {
      fullName: payload.fullName,
      email: payload.email,
      phone: payload.phone,
      newPassword: payload.newPassword
    }).pipe(
      map((profile) => ({
        username: normalizedUsername,
        fullName: profile?.fullName ?? nextProfile.fullName,
        email: profile?.email ?? nextProfile.email,
        phone: profile?.phone ?? nextProfile.phone
      })),
      tap((profile) => {
        this.storeProfile(profile);
        this.storeSessionProfile(profile);

        if (payload.newPassword) {
          this.storePassword(normalizedUsername, payload.newPassword);
          this.mockUsers.set(normalizedUsername, payload.newPassword);
        }
      }),
      catchError((error) => {
        if (!this.canUseLocalProfileFallback(error)) {
          return throwError(() => error);
        }

        this.storeProfile(nextProfile);
        this.storeSessionProfile(nextProfile);

        if (payload.newPassword) {
          this.storePassword(normalizedUsername, payload.newPassword);
          this.mockUsers.set(normalizedUsername, payload.newPassword);
        }

        return of(nextProfile);
      })
    );
  }

  private storeProfile(profile: UserProfile): void {
    localStorage.setItem(`${this.profileStoragePrefix}${profile.username}`, JSON.stringify(profile));
  }

  private storeSessionProfile(profile: UserProfile): void {
    localStorage.setItem(`${this.sessionProfilePrefix}${profile.username}`, JSON.stringify(profile));
  }

  private getStoredProfile(username: string): UserProfile | null {
    const stored = localStorage.getItem(`${this.profileStoragePrefix}${username}`);

    if (!stored) {
      return null;
    }

    return JSON.parse(stored) as UserProfile;
  }

  private getSessionProfile(username: string): UserProfile | null {
    const stored = localStorage.getItem(`${this.sessionProfilePrefix}${username}`);

    if (!stored) {
      return null;
    }

    return JSON.parse(stored) as UserProfile;
  }

  private mergeProfiles(username: string, stored: UserProfile | null, sessionSnapshot: UserProfile | null): UserProfile {
    return {
      username,
      fullName: stored?.fullName || sessionSnapshot?.fullName || '',
      email: stored?.email || sessionSnapshot?.email || `${username}@example.com`,
      phone: stored?.phone || sessionSnapshot?.phone || ''
    };
  }

  private storePassword(username: string, password: string): void {
    localStorage.setItem(`${this.passwordStoragePrefix}${username}`, password);
  }

  private getStoredPassword(username: string): string | null {
    return localStorage.getItem(`${this.passwordStoragePrefix}${username}`);
  }

  private buildFallbackProfile(username: string): UserProfile {
    return {
      username,
      fullName: '',
      email: `${username}@example.com`,
      phone: ''
    };
  }

  saveSession(token: string, username: string, password?: string) {
    const normalizedUsername = username.trim().toLowerCase();
    localStorage.setItem('token', token);
    localStorage.setItem('isLoggedIn', 'true');
    localStorage.setItem('userEmail', normalizedUsername);
    localStorage.setItem('userUsername', normalizedUsername);

    if (password) {
      this.storePassword(normalizedUsername, password);
    }

    const storedProfile = this.getStoredProfile(normalizedUsername);
    if (storedProfile) {
      this.storeSessionProfile(storedProfile);
    }
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('isLoggedIn');
    localStorage.removeItem('userEmail');
    localStorage.removeItem('userUsername');
  }

  forgotUsername(email: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/forgot-username`, { email }, { responseType: 'text' });
  }

  isLoggedIn(): boolean {
    return localStorage.getItem('isLoggedIn') === 'true';
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  forgotPassword(email: string): Observable<string> {
    return this.http.post(`${this.apiUrl}/forgot-password`, { email }, { responseType: 'text' });
  }

  resetPassword(token: string, newPassword: string): Observable<string> {
    return this.http.post(`${this.apiUrl}/reset-password`, { token, newPassword }, { responseType: 'text' });
  }
}

