import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { ChatHistoryMessage, ChatService } from '../../services/chat';
import { finalize, timeout } from 'rxjs';

interface UiChatMessage {
  role: 'user' | 'assistant' | 'suggestions';
  content: string;
  timestamp: string;
  isError?: boolean;
  suggestions?: string[];
}

@Component({
  selector: 'app-assistant',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './assistant.html',
  styleUrl: './assistant.css',
})
export class AssistantComponent implements OnInit {
  draftMessage = '';
  messages: UiChatMessage[] = [];
  isLoading = false;
  historyLoading = true;

  suggestedPrompts = [
    '💰 What\'s my total balance?',
    '📊 Show my spending this month',
    '💳 What are my recent transactions?',
    '🎯 Where am I spending the most?',
    '💡 How can I save more money?',
    '📈 Analyze my spending patterns'
  ];

  followUpSuggestions = [
    '📊 Break down my spending by category',
    '📅 Compare this week to last week',
    '💡 Give me tips to reduce spending',
    '🎯 What\'s my biggest expense?',
    '📈 Show me income vs expenses',
    '💰 How much have I saved this month?',
    '🔍 Find unusual transactions',
    '📉 Where can I cut costs?',
    '💳 Which account has the most activity?',
    '🏦 What are my recurring charges?',
    '📊 Show my daily spending average',
    '💸 When did I spend the most?'
  ];

  constructor(
    private chatService: ChatService,
    private cdr: ChangeDetectorRef,
    private sanitizer: DomSanitizer
  ) {}

  ngOnInit(): void {
    this.loadHistory();
  }

  useSuggestedPrompt(prompt: string): void {
    this.draftMessage = prompt.replace(/^[\p{Emoji}\s]+/u, '').trim();
    this.sendMessage();
  }

  sendMessage(): void {
    const message = this.draftMessage.trim();
    if (!message || this.isLoading) {
      return;
    }

    // Remove any existing suggestion messages
    this.messages = this.messages.filter(msg => msg.role !== 'suggestions');
    
    this.messages.push({
      role: 'user',
      content: message,
      timestamp: new Date().toISOString(),
    });

    this.draftMessage = '';
    this.isLoading = true;

    this.chatService.sendMessage(message).pipe(
      timeout(20000),
      finalize(() => {
        this.isLoading = false;
        this.cdr.detectChanges();
      }),
    ).subscribe({
      next: (response) => {
        if (this.isBackendErrorText(response.response)) {
          this.messages.push({
            role: 'assistant',
            content: 'I could not respond right now. Please try again shortly.',
            timestamp: new Date().toISOString(),
            isError: true,
          });
        } else {
          this.messages.push({
            role: 'assistant',
            content: response.response,
            timestamp: response.timestamp,
          });
        }
        
        // Add follow-up suggestions inline
        this.messages.push({
          role: 'suggestions',
          content: '',
          timestamp: new Date().toISOString(),
          suggestions: this.getRandomFollowUps()
        });
        
        this.cdr.detectChanges();
        setTimeout(() => this.scrollToBottom(), 100);
      },
      error: () => {
        this.messages.push({
          role: 'assistant',
          content: 'The assistant is taking too long to respond. Please try again in a moment.',
          timestamp: new Date().toISOString(),
          isError: true,
        });
        
        // Add follow-up suggestions even after error
        this.messages.push({
          role: 'suggestions',
          content: '',
          timestamp: new Date().toISOString(),
          suggestions: this.getRandomFollowUps()
        });
        
        this.cdr.detectChanges();
        setTimeout(() => this.scrollToBottom(), 100);
      },
    });
  }

  formatTime(timestamp: string): string {
    const date = new Date(timestamp);
    if (Number.isNaN(date.getTime())) {
      return '';
    }

    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }

  trackByIndex(index: number): number {
    return index;
  }

  private loadHistory(): void {
    this.chatService.getHistory().pipe(
      timeout(5000)
    ).subscribe({
      next: (history) => {
        this.messages = history.map((item) => this.mapHistoryItem(item));
        this.historyLoading = false;
        this.cdr.detectChanges();
        setTimeout(() => this.scrollToBottom(), 100);
      },
      error: (err) => {
        console.warn('History loading failed or timed out:', err);
        this.historyLoading = false;
        this.cdr.detectChanges();
      },
    });
  }

  private mapHistoryItem(item: ChatHistoryMessage): UiChatMessage {
    return {
      role: item.role,
      content: item.content,
      timestamp: item.createdAt,
    };
  }

  private isBackendErrorText(responseText: string): boolean {
    return responseText.startsWith('Error processing message:')
      || responseText.startsWith('Error parsing AI response:')
      || responseText.startsWith('The assistant timed out.')
      || responseText.includes('I could not respond right now')
      || responseText.includes('unavailable')
      || responseText.includes('Please try again');
  }

  clearChat(): void {
    if (!confirm('Are you sure you want to clear the entire conversation? This cannot be undone.')) {
      return;
    }

    this.chatService.clearHistory().subscribe({
      next: () => {
        this.messages = [];
      },
      error: () => {
        alert('Failed to clear chat history. Please try again.');
      },
    });
  }

  getRandomFollowUps(): string[] {
    const shuffled = [...this.followUpSuggestions].sort(() => Math.random() - 0.5);
    return shuffled.slice(0, 4);
  }

  formatMessageContent(content: string): SafeHtml {
    // Convert **bold** to <strong>bold</strong>
    let formatted = content.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>');
    // Convert newlines to <br>
    formatted = formatted.replace(/\n/g, '<br>');
    return this.sanitizer.sanitize(1, formatted) || '';
  }

  private scrollToBottom(): void {
    const chatHistory = document.querySelector('.chat-history');
    if (chatHistory) {
      chatHistory.scrollTop = chatHistory.scrollHeight;
    }
  }
}
