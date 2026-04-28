import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  BankAccountResponseDto,
  RecurringTransferRecord,
  TransactionsService,
} from '../../services/transactions';

interface TransferAccount {
  id: string;
  name: string;
  institution: string;
}

@Component({
  selector: 'app-recurring',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './recurring.html',
  styleUrl: './recurring.css',
})
export class RecurringComponent implements OnInit {
  accounts: TransferAccount[] = [];
  recurringTransfers: RecurringTransferRecord[] = [];
  fromAccountId = '';
  toAccountId = '';
  amount: number | null = null;
  frequency: 'weekly' | 'biweekly' | 'monthly' = 'monthly';
  startDate = '';
  note = '';
  isLoading = true;
  isSubmitting = false;
  errorMessage = '';
  successMessage = '';

  constructor(private readonly transactionsService: TransactionsService) {}

  ngOnInit(): void {
    this.startDate = new Date().toISOString().split('T')[0];
    this.loadData();
  }

  get canSubmit(): boolean {
    return (
      !this.isLoading &&
      !this.isSubmitting &&
      this.accounts.length >= 2 &&
      !!this.fromAccountId &&
      !!this.toAccountId &&
      this.amount !== null &&
      this.amount > 0 &&
      !!this.startDate
    );
  }

  createRecurringTransfer(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.canSubmit) {
      this.errorMessage = 'Complete all required fields before scheduling.';
      return;
    }

    if (this.fromAccountId === this.toAccountId) {
      this.errorMessage = 'Choose two different accounts.';
      return;
    }

    this.isSubmitting = true;
    this.transactionsService
      .createRecurringTransfer({
        fromPlaidAccountId: this.fromAccountId,
        toPlaidAccountId: this.toAccountId,
        amount: Number(this.amount),
        frequency: this.frequency,
        startDate: this.startDate,
        note: this.note.trim() || undefined,
      })
      .subscribe({
        next: (response) => {
          this.successMessage = response.message;
          this.amount = null;
          this.note = '';
          this.loadRecurringTransfers(true);
          this.isSubmitting = false;
        },
        error: (error) => {
          this.errorMessage =
            typeof error?.error?.message === 'string'
              ? error.error.message
              : 'Failed to create recurring transfer.';
          this.isSubmitting = false;
        },
      });
  }

  private loadData(): void {
    this.isLoading = true;
    this.transactionsService.getBankAccounts().subscribe({
      next: (response) => {
        this.accounts = response.accounts.map((account) => this.mapAccount(account));
        if (this.accounts.length >= 2) {
          this.fromAccountId = this.accounts[0].id;
          this.toAccountId = this.accounts[1].id;
        }
        this.loadRecurringTransfers();
      },
      error: () => {
        this.errorMessage = 'Unable to load accounts.';
        this.isLoading = false;
      },
    });
  }

  private loadRecurringTransfers(forceRefresh: boolean = false): void {
    this.transactionsService.getRecurringTransfers(forceRefresh).subscribe({
      next: (response) => {
        this.recurringTransfers = response.recurringTransfers;
        this.isLoading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load recurring transfers.';
        this.isLoading = false;
      },
    });
  }

  private mapAccount(account: BankAccountResponseDto): TransferAccount {
    return {
      id: account.plaidAccountId,
      name: account.accountName || 'Linked Account',
      institution: account.institutionName || 'Linked institution',
    };
  }
}
