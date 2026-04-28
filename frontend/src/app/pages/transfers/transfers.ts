import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BankAccountResponseDto, TransactionsService } from '../../services/transactions';

interface TransferAccount {
  id: string;
  name: string;
  institution: string;
  balance: number;
}

interface TransferRecord {
  timestamp: string;
  fromName: string;
  toName: string;
  amount: number;
}

@Component({
  selector: 'app-transfers',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './transfers.html',
  styleUrl: './transfers.css',
})
export class TransferComponent implements OnInit {
  accounts: TransferAccount[] = [];
  fromAccountId = '';
  toAccountId = '';
  amount: number | null = null;
  note = '';
  isLoading = true;
  isSubmitting = false;
  errorMessage = '';
  successMessage = '';
  transferHistory: TransferRecord[] = [];

  constructor(private readonly transactionsService: TransactionsService) {}

  ngOnInit(): void {
    this.loadAccounts();
  }

  get fromAccount(): TransferAccount | undefined {
    return this.accounts.find((account) => account.id === this.fromAccountId);
  }

  get toAccount(): TransferAccount | undefined {
    return this.accounts.find((account) => account.id === this.toAccountId);
  }

  get canSubmit(): boolean {
    return (
      !this.isLoading &&
      !this.isSubmitting &&
      this.accounts.length >= 2 &&
      !!this.fromAccountId &&
      !!this.toAccountId &&
      this.amount !== null
    );
  }

  submitTransfer(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.canSubmit) {
      this.errorMessage = 'Select two accounts and enter a transfer amount.';
      return;
    }

    if (this.fromAccountId === this.toAccountId) {
      this.errorMessage = 'Choose two different accounts.';
      return;
    }

    const transferAmount = Number(this.amount);
    if (!Number.isFinite(transferAmount) || transferAmount <= 0) {
      this.errorMessage = 'Enter a valid amount greater than $0.00.';
      return;
    }

    const from = this.fromAccount;
    const to = this.toAccount;
    if (!from || !to) {
      this.errorMessage = 'Selected account could not be found.';
      return;
    }

    if (from.balance < transferAmount) {
      this.errorMessage = 'Insufficient funds in the source account.';
      return;
    }

    this.isSubmitting = true;
    const summaryNote = this.note.trim();

    this.transactionsService
      .transferBetweenAccounts({
        fromPlaidAccountId: this.fromAccountId,
        toPlaidAccountId: this.toAccountId,
        amount: transferAmount,
        note: summaryNote || undefined,
      })
      .subscribe({
        next: () => {
          this.transferHistory.unshift({
            timestamp: new Date().toISOString(),
            fromName: from.name,
            toName: to.name,
            amount: transferAmount,
          });
          this.successMessage = summaryNote
            ? `Transferred $${transferAmount.toFixed(2)} from ${from.name} to ${to.name}. Note: ${summaryNote}`
            : `Transferred $${transferAmount.toFixed(2)} from ${from.name} to ${to.name}.`;
          this.amount = null;
          this.note = '';
          this.loadAccounts(true);
          this.isSubmitting = false;
        },
        error: (error) => {
          const backendMessage =
            error?.error?.message && typeof error.error.message === 'string'
              ? error.error.message
              : 'Transfer failed. Please try again.';
          this.errorMessage = backendMessage;
          this.isSubmitting = false;
        },
      });
  }

  private loadAccounts(forceRefresh: boolean = false): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.transactionsService.getBankAccounts(forceRefresh).subscribe({
      next: (response) => {
        this.accounts = response.accounts.map((account) => this.mapAccount(account));
        if (this.accounts.length >= 2) {
          this.fromAccountId = this.accounts[0].id;
          this.toAccountId = this.accounts[1].id;
        }
        this.isLoading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load linked accounts for transfers.';
        this.isLoading = false;
      },
    });
  }

  private mapAccount(account: BankAccountResponseDto): TransferAccount {
    return {
      id: account.plaidAccountId,
      name: account.accountName || 'Linked Account',
      institution: account.institutionName || 'Linked institution',
      balance: account.balance ?? 0,
    };
  }
}
