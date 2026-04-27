import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { AssistantComponent } from './assistant';
import { ChatService } from '../../services/chat';

class MockChatService {
  getHistory() {
    return of([]);
  }

  sendMessage() {
    return of({ response: 'Mock response', timestamp: new Date().toISOString() });
  }
}

describe('AssistantComponent', () => {
  let component: AssistantComponent;
  let fixture: ComponentFixture<AssistantComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AssistantComponent],
      providers: [{ provide: ChatService, useClass: MockChatService }],
    }).compileComponents();

    fixture = TestBed.createComponent(AssistantComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
