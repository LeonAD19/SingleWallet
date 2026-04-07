import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';

import { SettingsComponent } from '../../app/pages/settings/settings';
import { AuthService } from '../../app/services/auth';

describe('Story 9 - Settings profile management', () => {
    let component: SettingsComponent;
    let fixture: ComponentFixture<SettingsComponent>;
    let verifyPasswordMock: ReturnType<typeof vi.fn>;
    let getProfileMock: ReturnType<typeof vi.fn>;
    let updateProfileMock: ReturnType<typeof vi.fn>;

    beforeEach(async () => {
        verifyPasswordMock = vi.fn();
        getProfileMock = vi.fn();
        updateProfileMock = vi.fn();

        localStorage.setItem('userEmail', 'jose');
        getProfileMock.mockReturnValue(of({
            username: 'jose',
            fullName: 'Jose Alvarez',
            email: 'jose@example.com',
            phone: '111-111-1111'
        }));

        await TestBed.configureTestingModule({
            imports: [SettingsComponent],
            providers: [{
                provide: AuthService,
                useValue: {
                    verifyPassword: verifyPasswordMock,
                    getProfile: getProfileMock,
                    updateProfile: updateProfileMock
                }
            }]
        }).compileComponents();

        fixture = TestBed.createComponent(SettingsComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
        await fixture.whenStable();
    });

    it('should load profile and keep username read-only value', () => {
        expect(getProfileMock).toHaveBeenCalledWith('jose');
        expect(component.username).toBe('jose');
        expect(component.fullName).toBe('Jose Alvarez');
        expect(component.email).toBe('jose@example.com');
    });

    it('should verify password and unlock edits', () => {
        verifyPasswordMock.mockReturnValue(of(true));
        component.verifyPassword = 'test123';

        component.verifyAndUnlock();

        expect(verifyPasswordMock).toHaveBeenCalledWith('jose', 'test123');
        expect(component.isVerified).toBe(true);
        expect(component.showVerifyModal).toBe(false);
        expect(component.verifyError).toBe('');
    });

    it('should update full name, email, and phone but not username', () => {
        component.isVerified = true;
        component.fullName = 'Jose Updated';
        component.email = 'jose.updated@example.com';
        component.phone = '222-333-4444';
        component.newPassword = 'newpass123';
        component.confirmNewPassword = 'newpass123';

        updateProfileMock.mockReturnValue(of({
            username: 'jose',
            fullName: 'Jose Updated',
            email: 'jose.updated@example.com',
            phone: '222-333-4444'
        }));

        component.askSaveOrDiscard();
        expect(component.showSaveDecisionModal).toBe(true);

        component.saveChanges();

        expect(updateProfileMock).toHaveBeenCalledWith('jose', {
            fullName: 'Jose Updated',
            email: 'jose.updated@example.com',
            phone: '222-333-4444',
            newPassword: 'newpass123'
        });
        expect(component.username).toBe('jose');
        expect(component.saveSuccess).toBe(true);
        expect(component.saveError).toBe('');
        expect(component.showSaveDecisionModal).toBe(false);
    });

    it('should block save when new passwords do not match', () => {
        component.isVerified = true;
        component.fullName = 'Jose Updated';
        component.newPassword = 'abc123';
        component.confirmNewPassword = 'zzz999';

        component.askSaveOrDiscard();
        expect(component.showSaveDecisionModal).toBe(true);

        component.saveChanges();

        expect(updateProfileMock).not.toHaveBeenCalled();
        expect(component.saveError).toBe('New passwords do not match.');
    });

    it('should discard unsaved changes and restore profile values', () => {
        component.isVerified = true;
        component.fullName = 'Changed Name';
        component.email = 'changed@example.com';
        component.phone = '999-999-9999';
        component.newPassword = 'abc123';
        component.confirmNewPassword = 'abc123';

        component.askSaveOrDiscard();
        expect(component.showSaveDecisionModal).toBe(true);

        component.discardChanges();

        expect(component.showSaveDecisionModal).toBe(false);
        expect(component.fullName).toBe('Jose Alvarez');
        expect(component.email).toBe('jose@example.com');
        expect(component.phone).toBe('111-111-1111');
        expect(component.newPassword).toBe('');
        expect(component.confirmNewPassword).toBe('');
        expect(updateProfileMock).not.toHaveBeenCalled();
    });

    it('should show verify error for incorrect password', () => {
        verifyPasswordMock.mockReturnValue(throwError(() => ({ status: 401 })));
        component.verifyPassword = 'wrong';

        component.verifyAndUnlock();

        expect(component.isVerified).toBe(false);
        expect(component.verifyError).toBe('Incorrect password. Please try again.');
    });
});
