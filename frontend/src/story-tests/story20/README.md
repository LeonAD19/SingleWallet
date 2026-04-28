# Story 20 Test Plan

## Story
As a user, I want to access an AI assistant from the navigation menu so that I can ask questions about my finances in a conversational way.

## Automated Test File
- `src/story-tests/story20/assistant-story20.spec.ts`

## What This Test Is For
This test verifies the core Story 20 AI Assistant functionality:
- AI Assistant page loads with proper header and avatar
- Conversation history loads automatically on initialization
- Empty state displays when no conversation history exists
- Suggested prompts appear in sidebar and can be clicked
- Messages can be sent and appear in the chat
- AI responses are displayed with proper formatting (bold text)
- Follow-up suggestions appear inline after each AI response
- Typing indicator shows while waiting for response
- Error handling works for timeouts and backend errors
- Clear chat functionality with confirmation dialog
- Markdown formatting (`**bold**`) renders as actual bold text
- Previous suggestions are removed when sending new messages
- Chat composer input and send button work correctly
- UI elements enable/disable based on state (loading, empty message)

## Run Story 20 Test
From the `frontend` folder:

```bash
npm run test:story20
```

## Notes
- Frontend component test with mocked ChatService
- Tests cover UI behavior, state management, and user interactions
- No actual backend API calls - all services are mocked
- Includes tests for new inline follow-up suggestions feature
- Tests markdown rendering and sanitization for security
- Covers async loading states and change detection
