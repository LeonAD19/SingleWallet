import { TestBed } from '@angular/core/testing';
import { CanActivateFn, Router } from '@angular/router';
import { provideRouter } from '@angular/router';
import { authGuard } from '../app/guards/auth-guard';
import { AuthService } from '../app/services/auth';

describe('authGuard', () => {
  let authServiceSpy: { isLoggedIn: any };
  let router: Router;

  const executeGuard: CanActivateFn = (...guardParameters) =>
    TestBed.runInInjectionContext(() => authGuard(...guardParameters));

  beforeEach(() => {
    authServiceSpy = { isLoggedIn: vi.fn() };

    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: authServiceSpy }
      ]
    });

    router = TestBed.inject(Router);
  });

  it('should be resolvable', () => {
    expect(executeGuard).toBeTruthy();
  });

  it('should return true when the user is logged in', () => {
    authServiceSpy.isLoggedIn.mockReturnValue(true);
    const result = executeGuard({} as any, {} as any);
    expect(result).toBe(true);
  });

  it('should return false when the user is not logged in', () => {
    authServiceSpy.isLoggedIn.mockReturnValue(false);
    const result = executeGuard({} as any, {} as any);
    expect(result).toBe(false);
  });

  it('should redirect to /login when the user is not logged in', () => {
    authServiceSpy.isLoggedIn.mockReturnValue(false);
    const navigateSpy = vi.spyOn(router, 'navigate').mockImplementation(() => Promise.resolve(true));
    executeGuard({} as any, {} as any);
    expect(navigateSpy).toHaveBeenCalledWith(['/login']);
  });

  it('should NOT redirect when the user is logged in', () => {
    authServiceSpy.isLoggedIn.mockReturnValue(true);
    const navigateSpy = vi.spyOn(router, 'navigate').mockImplementation(() => Promise.resolve(true));
    executeGuard({} as any, {} as any);
    expect(navigateSpy).not.toHaveBeenCalled();
  });
});
