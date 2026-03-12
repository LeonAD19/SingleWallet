import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, of, throwError } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = '/api/auth';
  private readonly mockUsers = new Map<string, string>([
    ['jose', 'test123'],
    ['leon', 'test123'],
    ['jacob', 'test123'],
    ['nathaly', 'test123']
  ]);

  constructor(private http: HttpClient) {}

  register(username: string, fullName: string, email: string, password: string, phone: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/register`, { username, fullName, email, password, phone }, { responseType: 'text' });
  }

  login(email: string, password: string): Observable<string> {
    const normalizedEmail = email.trim().toLowerCase();

    return this.http.post(`${this.apiUrl}/login`, { email, password }, { responseType: 'text' }).pipe(
      catchError((error) => {
        if (this.canUseMockLogin(error) && this.isValidMockUser(normalizedEmail, password)) {
          return of(this.buildMockToken(normalizedEmail));
        }

        return throwError(() => error);
      })
    );
  }

  private canUseMockLogin(error: any): boolean {
    return error?.status === 0 || error?.status === 404 || error?.status >= 500;
  }

  private isValidMockUser(email: string, password: string): boolean {
    const expectedPassword = this.mockUsers.get(email);
    return expectedPassword !== undefined && password === expectedPassword;
  }

  private buildMockToken(email: string): string {
    return `mock-token-${email}`;
  }

  saveSession(token: string, email: string) {
    localStorage.setItem('token', token);
    localStorage.setItem('isLoggedIn', 'true');
    localStorage.setItem('userEmail', email);
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('isLoggedIn');
    localStorage.removeItem('userEmail');
  }

  isLoggedIn(): boolean {
    return localStorage.getItem('isLoggedIn') === 'true';
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }
}

