# Story 14 Test Plan

## Story
As a user, I want to view my cards on the accounts page and switch between card overview tabs.

## Automated Test File
- `src/story-tests/story14/accounts-story14.spec.ts`

## What This Test Is For
This test verifies the core Story 14 accounts-page behavior:
- Default view renders the card overview content
- Credit card tab is active by default
- Card count and key labels are shown
- Switching to the Add Bank/Card tab updates the page state and content

## Run Story 14 Test
From the `frontend` folder:

```bash
npm run test:story14
```

## Notes
- Frontend-only component test
- No backend API dependency for this story test
