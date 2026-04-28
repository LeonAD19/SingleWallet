import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { of, throwError, delay } from 'rxjs';
import { vi } from 'vitest';

import { AssistantComponent } from '../../app/pages/assistant/assistant';
import { ChatService } from '../../app/services/chat';

describe('Story 20 - AI Assistant', () => {
    let component: AssistantComponent;
    let fixture: ComponentFixture<AssistantComponent>;
    let chatService: any;
    let getHistoryMock: ReturnType<typeof vi.fn>;
    let sendMessageMock: ReturnType<typeof vi.fn>;
    let clearHistoryMock: ReturnType<typeof vi.fn>;

    beforeEach(async () => {
        getHistoryMock = vi.fn().mockReturnValue(of([]));
        sendMessageMock = vi.fn();
        clearHistoryMock = vi.fn().mockReturnValue(of({ response: 'History cleared' }));

        chatService = {
            getHistory: getHistoryMock,
            sendMessage: sendMessageMock,
            clearHistory: clearHistoryMock
        };

        await TestBed.configureTestingModule({
            imports: [AssistantComponent],
            providers: [{ provide: ChatService, useValue: chatService }]
        }).compileComponents();

        fixture = TestBed.createComponent(AssistantComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
        await fixture.whenStable();
    });

    it('should display AI Assistant header with avatar', () => {
        const header = fixture.nativeElement.textContent;
        expect(header).toContain('AI Assistant');
        expect(header).toContain('Your personal financial guide');
        
        const avatar = fixture.debugElement.query(By.css('.assistant-avatar'));
        expect(avatar).toBeTruthy();
    });

    it('should load conversation history on initialization', () => {
        expect(getHistoryMock).toHaveBeenCalled();
        expect(component.historyLoading).toBe(false);
    });

    it('should display empty state when no conversation history exists', () => {
        expect(component.messages.length).toBe(0);
        expect(fixture.nativeElement.textContent).toContain('No conversation history');
        expect(fixture.nativeElement.textContent).toContain('Example questions:');
    });

    it('should show suggested prompts in sidebar when no messages', () => {
        const promptChips = fixture.debugElement.queryAll(By.css('.prompt-chip'));
        expect(promptChips.length).toBeGreaterThan(0);
        expect(component.suggestedPrompts.length).toBe(6);
    });

    it('should send a message and display it in the chat', async () => {
        const mockResponse = {
            response: 'Your total balance is **$12,700.00**.',
            timestamp: new Date().toISOString()
        };
        sendMessageMock.mockReturnValue(of(mockResponse).pipe(delay(10)));

        component.draftMessage = 'What is my total balance?';
        component.sendMessage();
        fixture.detectChanges();

        // User message should appear immediately
        expect(component.messages.length).toBe(1);
        expect(component.messages[0].role).toBe('user');
        expect(component.messages[0].content).toBe('What is my total balance?');

        // Loading state should be active
        expect(component.isLoading).toBe(true);

        // Wait for response
        await new Promise(resolve => setTimeout(resolve, 50));
        fixture.detectChanges();

        // AI response should appear
        expect(component.messages.length).toBe(3); // user + assistant + suggestions
        expect(component.messages[1].role).toBe('assistant');
        expect(component.messages[1].content).toContain('$12,700.00');
        
        // Suggestions should appear inline
        expect(component.messages[2].role).toBe('suggestions');
        expect(component.messages[2].suggestions?.length).toBe(4);
        
        expect(component.isLoading).toBe(false);
    });

    it('should show typing indicator while loading', async () => {
        sendMessageMock.mockReturnValue(of({ response: 'Response', timestamp: new Date().toISOString() }).pipe(delay(50)));

        component.draftMessage = 'Test message';
        component.sendMessage();
        fixture.detectChanges();

        expect(component.isLoading).toBe(true);
        
        const typingIndicator = fixture.debugElement.query(By.css('.typing-indicator'));
        expect(typingIndicator).toBeTruthy();
        expect(fixture.nativeElement.textContent).toContain('Assistant is typing...');

        await new Promise(resolve => setTimeout(resolve, 100));
        fixture.detectChanges();

        expect(component.isLoading).toBe(false);
    });

    it('should render bold text from markdown formatting', async () => {
        const mockResponse = {
            response: 'Your balance is **$12,700.00** across all accounts.',
            timestamp: new Date().toISOString()
        };
        sendMessageMock.mockReturnValue(of(mockResponse));

        component.draftMessage = 'Balance?';
        component.sendMessage();
        fixture.detectChanges();
        await fixture.whenStable();

        const formatted = component.formatMessageContent(mockResponse.response);
        expect(formatted).toContain('<strong>$12,700.00</strong>');
    });

    it('should display follow-up suggestions inline after AI response', async () => {
        sendMessageMock.mockReturnValue(of({ response: 'Test response', timestamp: new Date().toISOString() }));

        component.draftMessage = 'Test';
        component.sendMessage();
        fixture.detectChanges();
        await fixture.whenStable();

        // Check that suggestions message was added
        const suggestionMessage = component.messages.find(m => m.role === 'suggestions');
        expect(suggestionMessage).toBeTruthy();
        expect(suggestionMessage?.suggestions?.length).toBe(4);

        fixture.detectChanges();
        
        // Check DOM for suggestion chips
        const suggestionChips = fixture.debugElement.queryAll(By.css('.suggestion-chip'));
        expect(suggestionChips.length).toBe(4);
    });

    it('should handle error responses gracefully', async () => {
        const errorResponse = {
            response: 'I could not respond right now. Please try again shortly.',
            timestamp: new Date().toISOString()
        };
        sendMessageMock.mockReturnValue(of(errorResponse));

        component.draftMessage = 'Test';
        component.sendMessage();
        fixture.detectChanges();
        await fixture.whenStable();

        // Error message should still have role 'assistant' but with isError flag
        const assistantMessage = component.messages.find(m => m.role === 'assistant');
        expect(assistantMessage).toBeTruthy();
        expect(assistantMessage?.isError).toBe(true);
        
        // Should still show follow-up suggestions after error
        const suggestionMessage = component.messages.find(m => m.role === 'suggestions');
        expect(suggestionMessage).toBeTruthy();
    });

    it('should handle timeout errors', async () => {
        sendMessageMock.mockReturnValue(throwError(() => new Error('Timeout')));

        component.draftMessage = 'Test';
        component.sendMessage();
        fixture.detectChanges();
        await fixture.whenStable();

        const errorMessage = component.messages.find(m => m.isError);
        expect(errorMessage).toBeTruthy();
        expect(errorMessage?.content).toContain('taking too long');
    });

    it('should clear chat history when clear button is clicked', async () => {
        // Add some messages first
        component.messages = [
            { role: 'user', content: 'Test', timestamp: new Date().toISOString() },
            { role: 'assistant', content: 'Response', timestamp: new Date().toISOString() }
        ];
        fixture.detectChanges();

        // Mock confirm dialog
        vi.spyOn(window, 'confirm').mockReturnValue(true);

        component.clearChat();
        await fixture.whenStable();

        expect(clearHistoryMock).toHaveBeenCalled();
        expect(component.messages.length).toBe(0);
    });

    it('should not clear chat if user cancels confirmation', () => {
        component.messages = [
            { role: 'user', content: 'Test', timestamp: new Date().toISOString() }
        ];

        vi.spyOn(window, 'confirm').mockReturnValue(false);

        component.clearChat();

        expect(clearHistoryMock).not.toHaveBeenCalled();
        expect(component.messages.length).toBe(1);
    });

    it('should show clear chat button only when messages exist', async () => {
        // Initially no messages (already set in beforeEach)
        let clearButton = fixture.debugElement.query(By.css('.clear-chat-btn'));
        expect(clearButton).toBeFalsy();

        // Add messages programmatically
        component.messages.push({ role: 'user', content: 'Test', timestamp: new Date().toISOString() });
        component['cdr'].detectChanges();
        fixture.detectChanges();
        await fixture.whenStable();

        clearButton = fixture.debugElement.query(By.css('.clear-chat-btn'));
        expect(clearButton).toBeTruthy();
    });

    it('should use suggested prompt when clicked', async () => {
        sendMessageMock.mockReturnValue(of({ response: 'Response', timestamp: new Date().toISOString() }));

        const prompt = component.suggestedPrompts[0];
        component.useSuggestedPrompt(prompt);
        fixture.detectChanges();
        await fixture.whenStable();

        // Should strip emoji and send clean message
        expect(sendMessageMock).toHaveBeenCalled();
        const sentMessage = sendMessageMock.mock.calls[0][0];
        expect(sentMessage).not.toContain('💰');
        expect(sentMessage).not.toContain('📊');
    });

    it('should remove previous suggestions when sending new message', () => {
        // Add initial messages with suggestions
        component.messages = [
            { role: 'user', content: 'First question', timestamp: new Date().toISOString() },
            { role: 'assistant', content: 'First answer', timestamp: new Date().toISOString() },
            { role: 'suggestions', content: '', timestamp: new Date().toISOString(), suggestions: ['Test 1', 'Test 2'] }
        ];

        sendMessageMock.mockReturnValue(of({ response: 'New response', timestamp: new Date().toISOString() }));

        component.draftMessage = 'Second question';
        component.sendMessage();
        fixture.detectChanges();

        // Old suggestions should be removed, only new ones present
        const suggestionMessages = component.messages.filter(m => m.role === 'suggestions');
        expect(suggestionMessages.length).toBe(1);
    });

    it('should display chat composer with input and send button', () => {
        const composer = fixture.debugElement.query(By.css('.composer'));
        expect(composer).toBeTruthy();

        const input = fixture.debugElement.query(By.css('input[name="draftMessage"]'));
        expect(input).toBeTruthy();
        expect(input.nativeElement.placeholder).toContain('spending, savings, or budgeting');

        const sendButton = fixture.debugElement.query(By.css('.composer button[type="submit"]'));
        expect(sendButton).toBeTruthy();
    });

    it('should disable send button when message is empty', () => {
        component.draftMessage = '';
        fixture.detectChanges();

        const sendButton = fixture.debugElement.query(By.css('.composer button[type="submit"]'));
        expect(sendButton.nativeElement.disabled).toBe(true);
    });

    it('should enable send button when message has content', () => {
        component.draftMessage = 'What is my balance?';
        fixture.detectChanges();

        const sendButton = fixture.debugElement.query(By.css('.composer button[type="submit"]'));
        expect(sendButton.nativeElement.disabled).toBe(false);
    });

    it('should format timestamps correctly', () => {
        const timestamp = '2026-04-28T15:30:00.000Z';
        const formatted = component.formatTime(timestamp);
        
        // Should return time in HH:MM format
        expect(formatted).toMatch(/\d{1,2}:\d{2}\s?(AM|PM)/i);
    });

    it('should return 4 random follow-up suggestions', () => {
        const suggestions = component.getRandomFollowUps();
        
        expect(suggestions.length).toBe(4);
        expect(component.followUpSuggestions).toContain(suggestions[0]);
    });
});
