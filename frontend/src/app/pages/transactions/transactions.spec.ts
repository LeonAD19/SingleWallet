import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { TransactionsComponent } from './transactions';
import { TransactionsService } from '../../services/transactions';

const transactionsServiceMock: Pick<
  TransactionsService,
  'getBankAccounts' | 'getTransactions' | 'syncBankAccounts' | 'syncTransactions'
> = {
  getBankAccounts: () =>
    of({
      accounts: [
        {
          id: 1,
          plaidAccountId: 'acc_1',
          accountName: 'Chase Checking',
          mask: '4821',
          balance: 5678.9,
          currency: 'USD',
          institutionName: 'Chase',
          createdAt: '2026-04-01T00:00:00',
        },
      ],
      totalAccounts: 1,
    }),
  getTransactions: () =>
    of({
      transactions: [
        {
          id: 10,
          plaidTransactionId: 'txn_1',
          amount: -6398.9,
          description: 'Dayforce',
          category: 'Payroll',
          transactionDate: '2026-04-05',
          type: 'credit',
          accountName: 'Chase Checking',
          institutionName: 'Chase',
          createdAt: '2026-04-05T00:00:00',
        },
        {
          id: 11,
          plaidTransactionId: 'txn_2',
          amount: 9.99,
          description: 'Netflix Subscription',
          category: 'Entertainment',
          transactionDate: '2026-04-06',
          type: 'debit',
          accountName: 'Chase Checking',
          institutionName: 'Chase',
          createdAt: '2026-04-06T00:00:00',
        },
      ],
      totalTransactions: 2,
    }),
  syncBankAccounts: () => of({ message: 'ok', syncedAccounts: 1 }),
  syncTransactions: () => of({ message: 'ok', syncedTransactions: 2 }),
};

describe('TransactionsComponent', () => {
  let component: TransactionsComponent;
  let fixture: ComponentFixture<TransactionsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TransactionsComponent],
      providers: [{ provide: TransactionsService, useValue: transactionsServiceMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(TransactionsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render transactions and account data from api mapping', () => {
    const nativeElement = fixture.nativeElement as HTMLElement;

    expect(nativeElement.querySelector('h1')?.textContent).toContain('Transactions');
    expect(nativeElement.textContent).toContain('Chase Checking');
    expect(nativeElement.textContent).toContain('Dayforce');
    expect(nativeElement.textContent).toContain('Netflix Subscription');
    expect(nativeElement.textContent).toContain('$5,678.90');
  });

  it('should filter transactions by search query', () => {
    const nativeElement = fixture.nativeElement as HTMLElement;
    const searchInput = nativeElement.querySelector('.search-input') as HTMLInputElement;
    searchInput.value = 'netflix';
    searchInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    expect(nativeElement.textContent).toContain('Netflix Subscription');
    expect(nativeElement.textContent).not.toContain('Dayforce');
  });

  it('should cycle sort mode: default -> highest -> lowest -> default', () => {
    expect(component.sortMode).toBe('default');

    component.cycleSortMode();
    expect(component.sortMode).toBe('amount_desc');
    expect(component.groupedTransactions[0].items[0].merchant).toBe('Dayforce');

    component.cycleSortMode();
    expect(component.sortMode).toBe('amount_asc');
    expect(component.groupedTransactions[0].items[0].merchant).toBe('Netflix Subscription');

    component.cycleSortMode();
    expect(component.sortMode).toBe('default');
  });
});
