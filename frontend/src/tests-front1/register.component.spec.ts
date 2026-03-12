import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { RegisterComponent } from '../app/pages/register/register';
import { AuthService } from '../app/services/auth';

describe('RegisterComponent', () => {
  let component: RegisterComponent;
  let fixture: ComponentFixture<RegisterComponent>;
  let authServiceSpy: { register: any };
  let router: Router;

  beforeEach(async () => {
    authServiceSpy = { register: vi.fn() };

    await TestBed.configureTestingModule({
      imports: [RegisterComponent],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: authServiceSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(RegisterComponent);
    component = fixture.componentInstance;
    router = TestBed.inject(Router);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialise all form fields to empty strings', () => {
    expect(component.fullName).toBe('');
    expect(component.username).toBe('');
    expect(component.email).toBe('');
    expect(component.phone).toBe('');
    expect(component.password).toBe('');
    expect(component.confirmPassword).toBe('');
  });

  // ── onRegister() ──────────────────────────────────────────────
  describe('onRegister()', () => {
    it('should set passwordMismatch and NOT call service when passwords differ', () => {
      component.password = 'abc123';
      component.confirmPassword = 'xyz999';
      component.onRegister();
      expect(component.passwordMismatch).toBe(true);
      expect(authServiceSpy.register).not.toHaveBeenCalled();
    });

    it('should clear passwordMismatch on a new submit attempt', () => {
      component.passwordMismatch = true;
      authServiceSpy.register.mockReturnValue(of(null));
      component.password = 'same';
      component.confirmPassword = 'same';
      component.onRegister();
      expect(component.passwordMismatch).toBe(false);
    });

    it('should call authService.register() with all 5 correct fields', () => {
      authServiceSpy.register.mockReturnValue(of(null));
      component.fullName = 'John Doe';
      component.username = 'johndoe';
      component.email = 'john@example.com';
      component.phone = '555-1234';
      component.password = 'pass123';
      component.confirmPassword = 'pass123';
      component.onRegister();
      expect(authServiceSpy.register).toHaveBeenCalledWith(
        'johndoe', 'John Doe', 'john@example.com', 'pass123', '555-1234'
      );
    });

    it('should navigate to /login on successful registration', () => {
      authServiceSpy.register.mockReturnValue(of(null));
      const navigateSpy = vi.spyOn(router, 'navigate').mockImplementation(() => Promise.resolve(true));
      component.password = 'pass123';
      component.confirmPassword = 'pass123';
      component.onRegister();
      expect(navigateSpy).toHaveBeenCalledWith(['/login']);
    });

    it('should show the server error message on 409 conflict', () => {
      authServiceSpy.register.mockReturnValue(
        throwError(() => ({ status: 409, error: 'Email already in use.' }))
      );
      component.password = 'pass123';
      component.confirmPassword = 'pass123';
      component.onRegister();
      expect(component.errorMessage).toBe('Email already in use.');
    });

    it('should show fallback conflict message when 409 has no error body', () => {
      authServiceSpy.register.mockReturnValue(
        throwError(() => ({ status: 409, error: null }))
      );
      component.password = 'pass123';
      component.confirmPassword = 'pass123';
      component.onRegister();
      expect(component.errorMessage).toBe('An account with that email or username already exists.');
    });

    it('should show generic error message on non-409 error', () => {
      authServiceSpy.register.mockReturnValue(throwError(() => ({ status: 500 })));
      component.password = 'pass';
      component.confirmPassword = 'pass';
      component.onRegister();
      expect(component.errorMessage).toBe('Registration failed. Please try again.');
    });

    it('should reset isLoading to false on error', () => {
      authServiceSpy.register.mockReturnValue(throwError(() => ({ status: 500 })));
      component.password = 'pass';
      component.confirmPassword = 'pass';
      component.onRegister();
      expect(component.isLoading).toBe(false);
    });
  });

  // ── togglePassword() ──────────────────────────────────────────
  describe('togglePassword()', () => {
    it('should toggle showPassword', () => {
      expect(component.showPassword).toBe(false);
      component.togglePassword();
      expect(component.showPassword).toBe(true);
      component.togglePassword();
      expect(component.showPassword).toBe(false);
    });
  });

  // ── toggleConfirmPassword() ───────────────────────────────────
  describe('toggleConfirmPassword()', () => {
    it('should toggle showConfirmPassword', () => {
      expect(component.showConfirmPassword).toBe(false);
      component.toggleConfirmPassword();
      expect(component.showConfirmPassword).toBe(true);
      component.toggleConfirmPassword();
      expect(component.showConfirmPassword).toBe(false);
    });
  });
});
