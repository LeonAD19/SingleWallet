import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ChatHistoryMessage {
  id: string;
  userId: string;
  role: 'user' | 'assistant';
  content: string;
  createdAt: string;
}

export interface ChatRequest {
  message: string;
}

export interface ChatResponse {
  response: string;
  timestamp: string;
}

@Injectable({
  providedIn: 'root',
})
export class ChatService {
  private readonly apiUrl = '/api/chat';

  constructor(private http: HttpClient) {}

  getHistory(): Observable<ChatHistoryMessage[]> {
    return this.http.get<ChatHistoryMessage[]>(`${this.apiUrl}/history`);
  }

  sendMessage(message: string): Observable<ChatResponse> {
    const payload: ChatRequest = { message };
    return this.http.post<ChatResponse>(`${this.apiUrl}/send`, payload);
  }

  clearHistory(): Observable<ChatResponse> {
    return this.http.delete<ChatResponse>(`${this.apiUrl}/history`);
  }
}
