import { TestBed } from '@angular/core/testing';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { AuthService } from '../app/services/auth';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        AuthService,
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
    localStorage.clear();
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  // ── login() ──────────────────────────────────────────────────
  describe('login()', () => {
    it('should POST to /api/auth/login with email and password', () => {
      service.login('test@example.com', 'password123').subscribe();
      const req = httpMock.expectOne('/api/auth/login');
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual({ email: 'test@example.com', password: 'password123' });
      req.flush('fake-jwt-token');
    });

    it('should return the token string on success', () => {
      let result = '';
      service.login('test@example.com', 'password123').subscribe(token => (result = token));
      httpMock.expectOne('/api/auth/login').flush('fake-jwt-token');
      expect(result).toBe('fake-jwt-token');
    });
  });

  // ── register() ───────────────────────────────────────────────
  describe('register()', () => {
    it('should POST to /api/auth/register with all 5 fields', () => {
      service.register('johndoe', 'John Doe', 'john@example.com', 'pass123', '555-1234').subscribe();
      const req = httpMock.expectOne('/api/auth/register');
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual({
        username: 'johndoe',
        fullName: 'John Doe',
        email: 'john@example.com',
        password: 'pass123',
        phone: '555-1234'
      });
      req.flush('', { status: 201, statusText: 'Created' });
    });
  });

  // ── saveSession() ─────────────────────────────────────────────
  describe('saveSession()', () => {
    it('should store token, isLoggedIn flag, and email in localStorage', () => {
      service.saveSession('my-token', 'user@example.com');
      expect(localStorage.getItem('token')).toBe('my-token');
      expect(localStorage.getItem('isLoggedIn')).toBe('true');
      expect(localStorage.getItem('userEmail')).toBe('user@example.com');
    });
  });

  // ── logout() ──────────────────────────────────────────────────
  describe('logout()', () => {
    it('should remove token, isLoggedIn, and userEmail from localStorage', () => {
      localStorage.setItem('token', 'some-token');
      localStorage.setItem('isLoggedIn', 'true');
      localStorage.setItem('userEmail', 'user@example.com');
      service.logout();
      expect(localStorage.getItem('token')).toBeNull();
      expect(localStorage.getItem('isLoggedIn')).toBeNull();
      expect(localStorage.getItem('userEmail')).toBeNull();
    });
  });

  // ── isLoggedIn() ──────────────────────────────────────────────
  describe('isLoggedIn()', () => {
    it('should return true when isLoggedIn is "true" in localStorage', () => {
      localStorage.setItem('isLoggedIn', 'true');
      expect(service.isLoggedIn()).toBe(true);
    });

    it('should return false when isLoggedIn is not set', () => {
      expect(service.isLoggedIn()).toBe(false);
    });
  });

  // ── getToken() ────────────────────────────────────────────────
  describe('getToken()', () => {
    it('should return the stored token', () => {
      localStorage.setItem('token', 'abc123');
      expect(service.getToken()).toBe('abc123');
    });

    it('should return null when no token is stored', () => {
      expect(service.getToken()).toBeNull();
    });
  });
});
