import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RecurringComponent } from './recurring';

describe('RecurringComponent', () => {
  let component: RecurringComponent;
  let fixture: ComponentFixture<RecurringComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RecurringComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(RecurringComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render the recurring payments heading and status', () => {
    const nativeElement = fixture.nativeElement as HTMLElement;

    expect(nativeElement.querySelector('h1')?.textContent).toContain('Recurring Payments');
    expect(nativeElement.querySelector('.eyebrow')?.textContent).toContain('Coming Soon');
    expect(nativeElement.querySelector('h2')?.textContent).toContain('Page under construction');
  });
});
