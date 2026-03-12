import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { SettingsComponent } from '../app/pages/settings/settings';
import { AuthService } from '../app/services/auth';

describe('SettingsComponent', () => {
  let component: SettingsComponent;
  let fixture: ComponentFixture<SettingsComponent>;
  let authServiceSpy: { login: any };

  beforeEach(async () => {
    authServiceSpy = { login: vi.fn() };
    localStorage.clear();

    await TestBed.configureTestingModule({
      imports: [SettingsComponent],
      providers: [
        { provide: AuthService, useValue: authServiceSpy },
        { provide: HttpClient, useValue: {} }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(SettingsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => localStorage.clear());

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load email from localStorage on construction', () => {
    localStorage.setItem('userEmail', 'stored@example.com');
    const fresh = TestBed.createComponent(SettingsComponent).componentInstance;
    expect(fresh.email).toBe('stored@example.com');
  });

  it('should default isVerified to false', () => {
    expect(component.isVerified).toBe(false);
  });

  it('should default showVerifyModal to false', () => {
    expect(component.showVerifyModal).toBe(false);
  });

  // ── openSettings() ────────────────────────────────────────────
  describe('openSettings()', () => {
    it('should open the verify modal', () => {
      component.openSettings();
      expect(component.showVerifyModal).toBe(true);
    });

    it('should clear verifyPassword and verifyError', () => {
      component.verifyPassword = 'oldpass';
      component.verifyError = 'old error';
      component.openSettings();
      expect(component.verifyPassword).toBe('');
      expect(component.verifyError).toBe('');
    });
  });

  // ── closeModal() ──────────────────────────────────────────────
  describe('closeModal()', () => {
    it('should close the verify modal', () => {
      component.showVerifyModal = true;
      component.closeModal();
      expect(component.showVerifyModal).toBe(false);
    });

    it('should clear verifyPassword and verifyError on close', () => {
      component.verifyPassword = 'somepass';
      component.verifyError = 'some error';
      component.closeModal();
      expect(component.verifyPassword).toBe('');
      expect(component.verifyError).toBe('');
    });
  });

  // ── verifyAndUnlock() ─────────────────────────────────────────
  describe('verifyAndUnlock()', () => {
    it('should set isVerified to true and close modal on correct password', () => {
      authServiceSpy.login.mockReturnValue(of('token'));
      component.showVerifyModal = true;
      component.verifyAndUnlock();
      expect(component.isVerified).toBe(true);
      expect(component.showVerifyModal).toBe(false);
    });

    it('should clear verifyPassword after successful verification', () => {
      authServiceSpy.login.mockReturnValue(of('token'));
      component.verifyPassword = 'correct';
      component.verifyAndUnlock();
      expect(component.verifyPassword).toBe('');
    });

    it('should set verifyError on wrong password', () => {
      authServiceSpy.login.mockReturnValue(throwError(() => ({ status: 401 })));
      component.verifyAndUnlock();
      expect(component.verifyError).toBe('Incorrect password. Please try again.');
    });

    it('should NOT set isVerified on wrong password', () => {
      authServiceSpy.login.mockReturnValue(throwError(() => ({ status: 401 })));
      component.verifyAndUnlock();
      expect(component.isVerified).toBe(false);
    });

    it('should clear verifyError at the start of each attempt', () => {
      authServiceSpy.login.mockReturnValue(of('token'));
      component.verifyError = 'previous error';
      component.verifyAndUnlock();
      expect(component.verifyError).toBe('');
    });
  });

  // ── saveChanges() ─────────────────────────────────────────────
  describe('saveChanges()', () => {
    it('should set saveError when new passwords do not match', () => {
      component.newPassword = 'abc123';
      component.confirmNewPassword = 'xyz999';
      component.saveChanges();
      expect(component.saveError).toBe('New passwords do not match.');
      expect(component.saveSuccess).toBe(false);
    });

    it('should set saveSuccess when new passwords match', () => {
      component.newPassword = 'match123';
      component.confirmNewPassword = 'match123';
      component.saveChanges();
      expect(component.saveSuccess).toBe(true);
      expect(component.saveError).toBe('');
    });

    it('should set saveSuccess when no new password is provided', () => {
      component.newPassword = '';
      component.confirmNewPassword = '';
      component.saveChanges();
      expect(component.saveSuccess).toBe(true);
    });

    it('should clear saveError on each attempt', () => {
      component.saveError = 'old error';
      component.newPassword = 'match';
      component.confirmNewPassword = 'match';
      component.saveChanges();
      expect(component.saveError).toBe('');
    });

    it('should clear saveSuccess at the start of each attempt', () => {
      component.saveSuccess = true;
      component.newPassword = 'a';
      component.confirmNewPassword = 'b';
      component.saveChanges();
      expect(component.saveSuccess).toBe(false);
    });
  });

  // ── Toggle methods ────────────────────────────────────────────
  describe('toggle methods', () => {
    it('should toggle showVerifyPassword', () => {
      expect(component.showVerifyPassword).toBe(false);
      component.toggleVerifyPassword();
      expect(component.showVerifyPassword).toBe(true);
      component.toggleVerifyPassword();
      expect(component.showVerifyPassword).toBe(false);
    });

    it('should toggle showNewPassword', () => {
      expect(component.showNewPassword).toBe(false);
      component.toggleNewPassword();
      expect(component.showNewPassword).toBe(true);
    });

    it('should toggle showConfirmNewPassword', () => {
      expect(component.showConfirmNewPassword).toBe(false);
      component.toggleConfirmNewPassword();
      expect(component.showConfirmNewPassword).toBe(true);
    });
  });
});
