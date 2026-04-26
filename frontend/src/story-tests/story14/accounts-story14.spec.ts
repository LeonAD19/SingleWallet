import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { of } from 'rxjs';

import { AccountsComponent } from '../../app/pages/accounts/accounts';
import { Accounts } from '../../app/services/accounts';

describe('Story 14 - Accounts overview', () => {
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
        }).compileComponents();

        fixture = TestBed.createComponent(AccountsComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
        await fixture.whenStable();
    });

    it('should render the credit card overview by default', () => {
        expect(component.activeTab).toBe('credit-cards');
        expect(fixture.nativeElement.textContent).toContain('My Cards');
        expect(fixture.nativeElement.textContent).toContain('Credit Cards');
        expect(fixture.nativeElement.textContent).toContain('Add Bank/Card');
        expect(fixture.nativeElement.textContent).toContain('$22,423.70');
        expect(fixture.debugElement.queryAll(By.css('.credit-card')).length).toBe(3);
    });

    it('should switch to the add bank/card panel when the tab is selected', async () => {
        const tabs = fixture.debugElement.queryAll(By.css('.tab-btn'));
        tabs[1].nativeElement.click();
        fixture.detectChanges();
        await fixture.whenStable();

        expect(component.activeTab).toBe('add-bank-card');
        expect(fixture.nativeElement.textContent).toContain('Add a bank or card');
        expect(fixture.nativeElement.textContent).toContain('Connect bank');
    });
});
