# Story 9 Test Plan

## Story
As a registered user, I want a dedicated settings page so that I can update my personal information while keeping my username read-only.

## Automated Test File
- `src/story-tests/story9/settings-story9.spec.ts`

## Run Story 9 Tests
From the `frontend` folder:

```bash
npm run test:story9
```

## Coverage
- Loads user profile data on settings page
- Verifies password before unlocking profile edits
- Prompts user to save or discard when unsaved edits are detected
- Updates full name, email, and phone successfully
- Keeps username unchanged (read-only)
- Blocks save when new passwords do not match
- Shows error for incorrect verification password

## Backend Note
Current Story 9 tests are frontend-only and use mocked service responses. They validate UI logic and service calls without backend API changes.
