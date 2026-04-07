import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TransactionsComponent } from './transactions';

describe('TransactionsComponent', () => {
  let component: TransactionsComponent;
  let fixture: ComponentFixture<TransactionsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TransactionsComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(TransactionsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render account and transaction mock data on the page', () => {
    const nativeElement = fixture.nativeElement as HTMLElement;

    expect(nativeElement.querySelector('h1')?.textContent).toContain('Transactions');
    expect(nativeElement.textContent).toContain('Chase Checking');
    expect(nativeElement.textContent).toContain('Dayforce');
    expect(nativeElement.textContent).toContain('Netflix Subscription');
    expect(nativeElement.textContent).toContain('$22,423.70');
  });
});
