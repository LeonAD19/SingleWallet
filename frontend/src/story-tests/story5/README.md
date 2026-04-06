# Story 5 Test Plan

## Story
As a user, I want to create a new account by filling out a registration form so that I can start using Single Wallet.

## Scope
This test plan validates the registration behavior implemented for Story 5:
- Password confirmation validation
- Backend registration call handling
- Success popup display
- Auto-redirect to login after successful registration
- Duplicate-account error handling

## Automated Test File
- `src/story-tests/story5/register-story5.spec.ts`

## Run Automated Tests (Story 5 only)
From the `frontend` folder:

```bash
npm run test:story5
```

Expected result:
- 1 test file passed
- 3 tests passed

## Manual Test Cases

### TC-5.1 Successful registration shows popup and redirects
Preconditions:
- Backend is running
- Test email/username does not already exist

Steps:
1. Open the Register page.
2. Fill in Full Name, Username, Email, Phone, Password, and Confirm Password with valid data.
3. Click Register.

Expected:
- Registration succeeds.
- A success popup appears with a confirmation message.
- After about 3 seconds, user is redirected to Login page.

### TC-5.2 Password mismatch blocks submit
Preconditions:
- Register page is open

Steps:
1. Enter different values for Password and Confirm Password.
2. Click Register.

Expected:
- Inline message shows: Passwords do not match.
- Registration request is not submitted.
- User remains on Register page.

### TC-5.3 Duplicate email/username shows error
Preconditions:
- Backend contains an existing account with same username or email

Steps:
1. Enter registration details using an existing username or email.
2. Click Register.

Expected:
- Error message is shown (for example: Account already exists).
- Success popup does not appear.
- No redirect occurs.

## Evidence to Capture for Submission
- Screenshot of successful popup before redirect
- Screenshot of password mismatch inline error
- Screenshot of duplicate-account error
- Terminal output showing Story 5 automated test pass

## Notes
- Redirect delay after successful registration is configured to 3 seconds.
