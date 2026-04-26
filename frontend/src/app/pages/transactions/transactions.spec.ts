import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { TransactionsComponent } from './transactions';
import { Accounts } from '../../services/accounts';

describe('TransactionsComponent', () => {
  let component: TransactionsComponent;
  let fixture: ComponentFixture<TransactionsComponent>;

  beforeEach(async () => {
    const accountsServiceStub = {
      getStoredBankAccounts: () => of({
        accounts: [
          {
            id: 1,
            plaidAccountId: 'acc_1',
            accountName: 'Checking',
            mask: '4821',
            balance: 5678.9,
            currency: 'USD',
            institutionName: 'Chase',
            createdAt: '2026-04-01T00:00:00',
          },
          {
            id: 2,
            plaidAccountId: 'acc_2',
            accountName: 'Savings',
            mask: '9302',
            balance: 6398.9,
            currency: 'USD',
            institutionName: 'Wells Fargo',
            createdAt: '2026-04-01T00:00:00',
          },
          {
            id: 3,
            plaidAccountId: 'acc_3',
            accountName: 'Rewards',
            mask: '1157',
            balance: 10345.9,
            currency: 'USD',
            institutionName: 'Bank of America',
            createdAt: '2026-04-01T00:00:00',
          },
        ],
        totalAccounts: 3,
      }),
      getStoredTransactions: () => of({
        transactions: [
          {
            id: 11,
            plaidTransactionId: 'txn_1',
            amount: -6398.9,
            description: 'Dayforce',
            category: 'Payroll',
            transactionDate: '2026-04-05',
            type: 'credit',
            accountName: 'Savings',
            institutionName: 'Wells Fargo',
            createdAt: '2026-04-05T00:00:00',
          },
          {
            id: 12,
            plaidTransactionId: 'txn_2',
            amount: 9.99,
            description: 'Netflix Subscription',
            category: 'Entertainment',
            transactionDate: '2026-04-06',
            type: 'debit',
            accountName: 'Rewards',
            institutionName: 'Bank of America',
            createdAt: '2026-04-06T00:00:00',
          },
        ],
        totalTransactions: 2,
      }),
      getLinkedInstitutions: () => of({ institutions: [], totalInstitutions: 0 }),
      syncBankAccounts: () => of({ message: 'ok', syncedAccounts: 0 }),
      syncTransactions: () => of({ message: 'ok', syncedTransactions: 0 }),
    };

    await TestBed.configureTestingModule({
      imports: [TransactionsComponent],
      providers: [{ provide: Accounts, useValue: accountsServiceStub }],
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
