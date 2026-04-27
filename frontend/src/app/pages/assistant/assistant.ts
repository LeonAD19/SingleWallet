import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ChatHistoryMessage, ChatService } from '../../services/chat';
import { finalize, timeout } from 'rxjs';

interface UiChatMessage {
  role: 'user' | 'assistant';
  content: string;
  timestamp: string;
  isError?: boolean;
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
  errorMessage = '';

  constructor(private chatService: ChatService) {}

  ngOnInit(): void {
    this.loadHistory();
  }

  sendMessage(): void {
    const message = this.draftMessage.trim();
    if (!message || this.isLoading) {
      return;
    }

    this.errorMessage = '';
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
      }),
    ).subscribe({
      next: (response) => {
        if (this.isBackendErrorText(response.response)) {
          this.errorMessage = 'The assistant is taking too long or is unavailable. Please try again.';
          this.messages.push({
            role: 'assistant',
            content: 'I could not respond right now. Please try again shortly.',
            timestamp: new Date().toISOString(),
            isError: true,
          });
          return;
        }

        this.messages.push({
          role: 'assistant',
          content: response.response,
          timestamp: response.timestamp,
        });
      },
      error: () => {
        this.errorMessage = 'The assistant is unavailable right now. Please try again in a moment.';
        this.messages.push({
          role: 'assistant',
          content: 'I could not respond right now. Please try again shortly.',
          timestamp: new Date().toISOString(),
          isError: true,
        });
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
    this.chatService.getHistory().subscribe({
      next: (history) => {
        this.messages = history.map((item) => this.mapHistoryItem(item));
        this.historyLoading = false;
      },
      error: () => {
        this.errorMessage = 'Could not load your previous conversation. You can still start a new chat below.';
        this.historyLoading = false;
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
      || responseText.startsWith('The assistant timed out.');
  }
}
