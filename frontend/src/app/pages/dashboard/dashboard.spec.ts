import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { DashboardComponent } from './dashboard';
import { TransactionsService } from '../../services/transactions';

const transactionsServiceMock: Pick<
  TransactionsService,
  'getBankAccounts' | 'getTransactions' | 'getPlaidAccounts' | 'syncBankAccounts' | 'syncTransactions'
> = {
  getBankAccounts: () =>
    of({
      accounts: [
        {
          id: 1,
          plaidAccountId: 'acc_1',
          accountName: 'Chase Checking',
          mask: '4821',
          balance: 1200.45,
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
          id: 1,
          plaidTransactionId: 'txn_1',
          amount: -200,
          description: 'Payroll',
          category: 'Income',
          transactionDate: '2026-04-20',
          type: 'credit',
          accountName: 'Chase Checking',
          institutionName: 'Chase',
          createdAt: '2026-04-20T00:00:00',
        },
      ],
      totalTransactions: 1,
    }),
  getPlaidAccounts: () =>
    of({
      accounts: [
        {
          accountId: 'acc_1',
          name: 'Plaid Checking',
          officialName: 'Plaid Gold Standard',
          type: 'depository',
          subtype: 'checking',
          currentBalance: 1200.45,
          availableBalance: 1200.45,
          institutionName: 'Platypus Bank',
          itemId: 'item_1',
        },
      ],
      totalAccounts: 1,
      totalBalance: 1200.45,
    }),
  syncBankAccounts: () => of({ message: 'ok', syncedAccounts: 1 }),
  syncTransactions: () => of({ message: 'ok', syncedTransactions: 1 }),
};

describe('DashboardComponent', () => {
  let component: DashboardComponent;
  let fixture: ComponentFixture<DashboardComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DashboardComponent],
      providers: [{ provide: TransactionsService, useValue: transactionsServiceMock }],
    })
    .compileComponents();

    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render connect to plaid button and synced data', () => {
    const native = fixture.nativeElement as HTMLElement;
    expect(native.textContent).toContain('Sync data');
    expect(native.textContent).toContain('1 synced account');
    expect(native.textContent).toContain('Payroll');
  });
});
