import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { RecurringComponent } from './recurring';
import { TransactionsService } from '../../services/transactions';

describe('RecurringComponent', () => {
  let component: RecurringComponent;
  let fixture: ComponentFixture<RecurringComponent>;

  const transactionsServiceMock = {
    getBankAccounts: () =>
      of({
        accounts: [
          {
            id: 1,
            plaidAccountId: 'acc-1',
            accountName: 'Checking',
            mask: '1234',
            balance: 1500,
            currency: 'USD',
            institutionName: 'Test Bank',
            createdAt: '2026-01-01T00:00:00Z',
          },
          {
            id: 2,
            plaidAccountId: 'acc-2',
            accountName: 'Savings',
            mask: '5678',
            balance: 2200,
            currency: 'USD',
            institutionName: 'Test Bank',
            createdAt: '2026-01-01T00:00:00Z',
          },
        ],
        totalAccounts: 2,
      }),
    getRecurringTransfers: () => of({ recurringTransfers: [], totalRecurringTransfers: 0 }),
    createRecurringTransfer: () =>
      of({
        message: 'Recurring transfer created',
        recurringTransfer: {
          id: 99,
          fromPlaidAccountId: 'acc-1',
          toPlaidAccountId: 'acc-2',
          amount: 100,
          frequency: 'monthly',
          startDate: '2026-04-28',
          note: 'Savings',
          status: 'active',
          createdAt: '2026-04-28T00:00:00Z',
        },
      }),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RecurringComponent],
      providers: [{ provide: TransactionsService, useValue: transactionsServiceMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(RecurringComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render recurring page form', () => {
    const nativeElement = fixture.nativeElement as HTMLElement;
    expect(nativeElement.querySelector('h1')?.textContent).toContain('Recurring Payments');
    expect(nativeElement.querySelector('.eyebrow')?.textContent).toContain('Schedule Setup');
    expect(nativeElement.querySelector('button')?.textContent).toContain('Schedule recurring charge');
  });

  it('should submit recurring transfer', () => {
    component.fromAccountId = 'acc-1';
    component.toAccountId = 'acc-2';
    component.amount = 100;
    component.frequency = 'monthly';
    component.startDate = '2026-04-28';
    component.note = 'Savings';

    component.createRecurringTransfer();

    expect(component.errorMessage).toBe('');
    expect(component.successMessage).toBe('Recurring transfer created');
  });
});
