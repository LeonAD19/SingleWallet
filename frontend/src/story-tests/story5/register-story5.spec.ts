import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';

import { RegisterComponent } from '../../app/pages/register/register';
import { AuthService } from '../../app/services/auth';

describe('Story 5 - Registration flow', () => {
    let component: RegisterComponent;
    let fixture: ComponentFixture<RegisterComponent>;
    let router: Router;
    let registerMock: ReturnType<typeof vi.fn>;

    beforeEach(async () => {
        registerMock = vi.fn();

        await TestBed.configureTestingModule({
            imports: [RegisterComponent],
            providers: [provideRouter([]), { provide: AuthService, useValue: { register: registerMock } }]
        }).compileComponents();

        fixture = TestBed.createComponent(RegisterComponent);
        component = fixture.componentInstance;
        router = TestBed.inject(Router);
        await fixture.whenStable();
    });

    it('should block submit when passwords do not match', () => {
        component.password = 'abc123';
        component.confirmPassword = 'different';

        component.onRegister();

        expect(component.passwordMismatch).toBe(true);
        expect(registerMock).not.toHaveBeenCalled();
    });

    it('should show success popup and redirect to login after 3 seconds', () => {
        registerMock.mockReturnValue(of('registered'));
        const navigateSpy = vi.spyOn(router, 'navigate');
        vi.useFakeTimers();

        component.username = 'newuser';
        component.fullName = 'New User';
        component.email = 'new.user@example.com';
        component.phone = '123-456-7890';
        component.password = 'secret123';
        component.confirmPassword = 'secret123';

        component.onRegister();

        expect(component.showSuccessPopup).toBe(true);
        expect(navigateSpy).not.toHaveBeenCalled();

        vi.advanceTimersByTime(2999);
        expect(navigateSpy).not.toHaveBeenCalled();

        vi.advanceTimersByTime(1);
        expect(navigateSpy).toHaveBeenCalledWith(['/login']);

        vi.useRealTimers();
    });

    it('should show duplicate-account error message for 409 response', () => {
        registerMock.mockReturnValue(throwError(() => ({ status: 409, error: 'Account already exists' })));

        component.username = 'existinguser';
        component.fullName = 'Existing User';
        component.email = 'existing@example.com';
        component.phone = '123-456-7890';
        component.password = 'secret123';
        component.confirmPassword = 'secret123';

        component.onRegister();

        expect(component.errorMessage).toBe('Account already exists');
        expect(component.showSuccessPopup).toBe(false);
    });
});
