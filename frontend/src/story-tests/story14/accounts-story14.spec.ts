import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';

import { AccountsComponent } from '../../app/pages/accounts/accounts';

describe('Story 14 - Accounts overview', () => {
    let component: AccountsComponent;
    let fixture: ComponentFixture<AccountsComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [AccountsComponent]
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
