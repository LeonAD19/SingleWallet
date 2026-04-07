# Story 9 Backend Handoff (Settings/Profile)

## Current Frontend Status
- Verify password step calls `POST /api/auth/login`.
- Settings profile load/save is currently mocked on frontend using local storage.
- Username is read-only in UI and must stay read-only in backend update logic.

## What We Need From Backend

### 1) Get user profile
- Method: `GET`
- Endpoint: `/api/users/{username}/profile`
- Purpose: Prefill Settings page fields when user opens Settings.
- Response example:

```json
{
  "username": "nathingol",
  "fullName": "Nathaly Ingol",
  "email": "nathingol@example.com",
  "phone": "123-456-7890"
}
```

### 2) Update user profile
- Method: `PATCH` (or `PUT` if preferred by team)
- Endpoint: `/api/users/{username}/profile`
- Purpose: Save Settings changes.
- Request body example:

```json
{
  "fullName": "Nathaly Ingol",
  "email": "nathingol@example.com",
  "phone": "123-456-7890",
  "newPassword": "optional-new-password"
}
```

- Required behavior:
  - `username` cannot be changed (ignore if sent, or reject).
  - Return updated profile in success response.

### 3) Verify current password (optional dedicated endpoint)
Option A (preferred for clear semantics):
- Method: `POST`
- Endpoint: `/api/users/{username}/verify-password`
- Request body:

```json
{
  "password": "current-password"
}
```

Option B (already in use):
- Continue using `POST /api/auth/login` with username/password.

## Error/Status Contract
- `200` or `204`: Successful verify/update.
- `400`: Invalid payload format.
- `401`: Wrong current password or unauthorized.
- `404`: User not found.
- `409`: Email conflict (if email already exists).
- `500`: Server error.

## Frontend Integration Expectations
- Verify action should return quickly so UI does not stay in loading state.
- Settings should load existing profile values automatically.
- Save action supports:
  - Save edited full name/email/phone
  - Optional password change
  - Username remains read-only
- Frontend should be able to display backend error messages for 401/409.

## Suggested Validation Rules
- Email format validation
- Phone format normalization/validation
- Password strength checks when `newPassword` is present

## Notes For Team
- Story 9 frontend tests already pass using mock service behavior.
- Once backend endpoints are ready, frontend can replace local storage mock calls with API calls without changing UI flow.
