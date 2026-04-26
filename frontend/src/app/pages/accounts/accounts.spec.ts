import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { AccountsComponent } from './accounts';
import { Accounts } from '../../services/accounts';

describe('AccountsComponent', () => {
  let component: AccountsComponent;
  let fixture: ComponentFixture<AccountsComponent>;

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
      getStoredTransactions: () => of({ transactions: [], totalTransactions: 0 }),
      getLinkedInstitutions: () => of({ institutions: [], totalInstitutions: 0 }),
      syncBankAccounts: () => of({ message: 'ok', syncedAccounts: 0 }),
      syncTransactions: () => of({ message: 'ok', syncedTransactions: 0 }),
    };

    await TestBed.configureTestingModule({
      imports: [AccountsComponent],
      providers: [{ provide: Accounts, useValue: accountsServiceStub }],
    })
    .compileComponents();

    fixture = TestBed.createComponent(AccountsComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
