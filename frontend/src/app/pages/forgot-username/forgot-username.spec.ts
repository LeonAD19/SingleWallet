import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';

import { ForgotUsernameComponent } from './forgot-username';
import { AuthService } from '../../services/auth';

describe('ForgotUsernameComponent', () => {
  let component: ForgotUsernameComponent;
  let fixture: ComponentFixture<ForgotUsernameComponent>;
  let authServiceSpy: jasmine.SpyObj<AuthService>;

  beforeEach(async () => {
    authServiceSpy = jasmine.createSpyObj('AuthService', ['forgotUsername']);

    await TestBed.configureTestingModule({
      imports: [ForgotUsernameComponent],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: authServiceSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ForgotUsernameComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  // ─── Component creation ───────────────────────────────────────────────────

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize with empty email and no messages', () => {
    expect(component.email).toBe('');
    expect(component.successMessage).toBe('');
    expect(component.errorMessage).toBe('');
    expect(component.isLoading).toBeFalse();
  });

  // ─── onSubmit — success ───────────────────────────────────────────────────

  it('should call authService.forgotUsername with the entered email', () => {
    authServiceSpy.forgotUsername.and.returnValue(of(''));
    component.email = 'user@example.com';

    component.onSubmit();

    expect(authServiceSpy.forgotUsername).toHaveBeenCalledOnceWith('user@example.com');
  });

  it('should set successMessage on successful submission', () => {
    authServiceSpy.forgotUsername.and.returnValue(of(''));
    component.email = 'user@example.com';

    component.onSubmit();

    expect(component.successMessage).toBe(
      'If an account exists with that email, your username has been sent.'
    );
    expect(component.errorMessage).toBe('');
  });

  it('should set isLoading to false after successful submission', () => {
    authServiceSpy.forgotUsername.and.returnValue(of(''));
    component.email = 'user@example.com';

    component.onSubmit();

    expect(component.isLoading).toBeFalse();
  });

  // ─── onSubmit — loading state ─────────────────────────────────────────────

  it('should clear previous messages when a new submission starts', () => {
    authServiceSpy.forgotUsername.and.returnValue(of(''));
    component.successMessage = 'old success';
    component.errorMessage = 'old error';

    component.onSubmit();

    // Messages are cleared at the start; success is set after the observable resolves
    expect(component.errorMessage).toBe('');
    expect(component.successMessage).toBe(
      'If an account exists with that email, your username has been sent.'
    );
  });

  // ─── onSubmit — error ─────────────────────────────────────────────────────

  it('should set errorMessage on service error', () => {
    authServiceSpy.forgotUsername.and.returnValue(throwError(() => new Error('Server error')));
    component.email = 'user@example.com';

    component.onSubmit();

    expect(component.errorMessage).toBe('Something went wrong. Please try again.');
    expect(component.successMessage).toBe('');
  });

  it('should set isLoading to false after a service error', () => {
    authServiceSpy.forgotUsername.and.returnValue(throwError(() => new Error('Network failure')));
    component.email = 'user@example.com';

    component.onSubmit();

    expect(component.isLoading).toBeFalse();
  });

  it('should not show successMessage when service returns an error', () => {
    authServiceSpy.forgotUsername.and.returnValue(throwError(() => new Error('500')));
    component.email = 'user@example.com';

    component.onSubmit();

    expect(component.successMessage).toBe('');
    expect(component.errorMessage).not.toBe('');
  });
});
