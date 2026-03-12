# Frontend Unit Tests: tests-front1

## Nathaly & Jacob unit tests for Frontend

Unit tests for the SingleWallet Angular frontend. All tests run without a backend, HTTP calls and services are mocked.

## Files

| File | What it tests |
|---|---|
| `auth.service.spec.ts` | `AuthService` - login, register, saveSession, logout, isLoggedIn, getToken |
| `login.component.spec.ts` | `LoginComponent` - form behavior, success/error handling, password toggle |
| `register.component.spec.ts` | `RegisterComponent` - field validation, password mismatch, registration flow |
| `auth-guard.spec.ts` | `authGuard` - allows authenticated users, redirects unauthenticated users to `/login` |
| `settings.component.spec.ts` | `SettingsComponent` - password verify modal, unlock flow, save validation |

## Running the Tests

From the `frontend/` directory:

```bash
# Run all tests (includes these + specs)
npx ng test

# Run only these tests (Frontend)
npx ng test --include="src/tests-front1/**/*.spec.ts"
```

## Notes

- Uses **Vitest** (configured via `tsconfig.spec.json` with `vitest/globals`)
- Mocks use `vi.fn()` and `vi.spyOn()`
- No backend or database required
