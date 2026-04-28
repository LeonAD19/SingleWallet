import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { TransactionsService } from '../../services/transactions';

import { TransferComponent } from './transfers';

describe('TransferComponent', () => {
  let component: TransferComponent;
  let fixture: ComponentFixture<TransferComponent>;

  const transactionsServiceMock = {
    getBankAccounts: () =>
      of({
        accounts: [
          {
            id: 1,
            plaidAccountId: 'acc-1',
            accountName: 'Checking',
            mask: '1234',
            balance: 1000,
            currency: 'USD',
            institutionName: 'Test Bank',
            createdAt: '2026-01-01T00:00:00Z',
          },
          {
            id: 2,
            plaidAccountId: 'acc-2',
            accountName: 'Savings',
            mask: '5678',
            balance: 500,
            currency: 'USD',
            institutionName: 'Test Bank',
            createdAt: '2026-01-01T00:00:00Z',
          },
        ],
        totalAccounts: 2,
      }),
    transferBetweenAccounts: () =>
      of({
        message: 'Transfer completed',
        transfer: {
          message: 'Transfer completed',
          fromPlaidAccountId: 'acc-1',
          toPlaidAccountId: 'acc-2',
          amount: 100,
          fromBalance: 900,
          toBalance: 600,
        },
      }),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TransferComponent],
      providers: [{ provide: TransactionsService, useValue: transactionsServiceMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(TransferComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render transfer form', () => {
    const nativeElement = fixture.nativeElement as HTMLElement;

    expect(nativeElement.querySelector('h1')?.textContent).toContain('Transfer');
    expect(nativeElement.querySelector('.eyebrow')?.textContent).toContain('Internal Transfer');
    expect(nativeElement.querySelector('button')?.textContent).toContain('Transfer funds');
  });

  it('should transfer amount between accounts', () => {
    component.fromAccountId = 'acc-1';
    component.toAccountId = 'acc-2';
    component.amount = 100;

    component.submitTransfer();

    expect(component.errorMessage).toBe('');
    expect(component.successMessage).toContain('Transferred $100.00 from Checking to Savings');
    expect(component.transferHistory.length).toBe(1);
  });

  it('should block transfer with insufficient funds', () => {
    component.fromAccountId = 'acc-2';
    component.toAccountId = 'acc-1';
    component.amount = 999;

    component.submitTransfer();

    expect(component.errorMessage).toBe('Insufficient funds in the source account.');
    expect(component.successMessage).toBe('');
  });
});
