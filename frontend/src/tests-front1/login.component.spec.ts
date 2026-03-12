import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { LoginComponent } from '../app/pages/login/login';
import { AuthService } from '../app/services/auth';

describe('LoginComponent', () => {
  let component: LoginComponent;
  let fixture: ComponentFixture<LoginComponent>;
  let authServiceSpy: { login: any; saveSession: any; isLoggedIn: any };
  let router: Router;

  beforeEach(async () => {
    authServiceSpy = { login: vi.fn(), saveSession: vi.fn(), isLoggedIn: vi.fn() };

    await TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: authServiceSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    router = TestBed.inject(Router);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialise email and password to empty strings', () => {
    expect(component.email).toBe('');
    expect(component.password).toBe('');
  });

  it('should render an email input and a password input', () => {
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('input[type="email"], input[name="email"]')).toBeTruthy();
    expect(el.querySelector('input[type="password"], input[name="password"]')).toBeTruthy();
  });

  // ── onLogin() ─────────────────────────────────────────────────
  describe('onLogin()', () => {
    it('should call authService.login() with the entered email and password', () => {
      authServiceSpy.login.mockReturnValue(of('token'));
      component.email = 'user@example.com';
      component.password = 'pass123';
      component.onLogin();
      expect(authServiceSpy.login).toHaveBeenCalledWith('user@example.com', 'pass123');
    });

    it('should call saveSession and navigate to /dashboard on success', () => {
      authServiceSpy.login.mockReturnValue(of('fake-token'));
      const navigateSpy = vi.spyOn(router, 'navigate').mockImplementation(() => Promise.resolve(true));
      component.email = 'user@example.com';
      component.password = 'pass123';
      component.onLogin();
      expect(authServiceSpy.saveSession).toHaveBeenCalledWith('fake-token', 'user@example.com');
      expect(navigateSpy).toHaveBeenCalledWith(['/dashboard']);
    });

    it('should show "Invalid email or password." on 401 error', () => {
      authServiceSpy.login.mockReturnValue(throwError(() => ({ status: 401 })));
      component.email = 'user@example.com';
      component.password = 'wrong';
      component.onLogin();
      expect(component.errorMessage).toBe('Invalid email or password.');
    });

    it('should show generic error message on non-401 error', () => {
      authServiceSpy.login.mockReturnValue(throwError(() => ({ status: 500 })));
      component.onLogin();
      expect(component.errorMessage).toBe('Login failed. Please try again.');
    });

    it('should set isLoading back to false on error', () => {
      authServiceSpy.login.mockReturnValue(throwError(() => ({ status: 500 })));
      component.onLogin();
      expect(component.isLoading).toBe(false);
    });

    it('should clear errorMessage at the start of each attempt', () => {
      component.errorMessage = 'old error';
      authServiceSpy.login.mockReturnValue(of('token'));
      component.onLogin();
      expect(component.errorMessage).toBe('');
    });
  });

  // ── togglePasswordVisibility() ────────────────────────────────
  describe('togglePasswordVisibility()', () => {
    it('should toggle showPassword from false to true', () => {
      expect(component.showPassword).toBe(false);
      component.togglePasswordVisibility();
      expect(component.showPassword).toBe(true);
    });

    it('should toggle showPassword back to false on second call', () => {
      component.togglePasswordVisibility();
      component.togglePasswordVisibility();
      expect(component.showPassword).toBe(false);
    });
  });
});
