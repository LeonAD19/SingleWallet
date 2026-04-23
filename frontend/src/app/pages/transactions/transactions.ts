import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { forkJoin, of } from 'rxjs';
import { catchError, switchMap } from 'rxjs/operators';
import {
  BankAccountResponseDto,
  TransactionResponseDto,
  TransactionsService,
} from '../../services/transactions';

interface LinkedAccount {
  plaidAccountId: string;
  name: string;
  mask: string;
  type: string;
  balance: number;
}

interface TransactionItem {
  merchant: string;
  date: string;
  amount: number;
  direction: 'credit' | 'debit';
  category: string;
  categoryIcon: string;
  accountName: string;
  status: string;
}

@Component({
  selector: 'app-transactions',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './transactions.html',
  styleUrl: './transactions.css',
})
export class TransactionsComponent implements OnInit {
  readonly tabs = ['All', 'Receipts'];

  linkedAccounts: LinkedAccount[] = [];
  transactions: TransactionItem[] = [];
  groupedTransactions: Array<{ date: string; total: number; items: TransactionItem[] }> = [];
  selectedAccountId: string | null = null;
  isAccountLoading = false;
  isLoading = true;
  errorMessage = '';
  private storedTransactions: TransactionResponseDto[] = [];

  constructor(private readonly transactionsService: TransactionsService) {}

  ngOnInit(): void {
    this.loadData();
  }

  get totalBalance(): number {
    return this.linkedAccounts.reduce((sum, account) => sum + account.balance, 0);
  }

  get postedTransactions(): number {
    return this.transactions.filter((transaction) => transaction.status === 'Posted').length;
  }

  get moneyIn(): number {
    return this.transactions
      .filter((transaction) => transaction.direction === 'credit')
      .reduce((sum, transaction) => sum + transaction.amount, 0);
  }

  get moneyOut(): number {
    return this.transactions
      .filter((transaction) => transaction.direction === 'debit')
      .reduce((sum, transaction) => sum + transaction.amount, 0);
  }

  private loadData(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.selectedAccountId = null;

    this.fetchStoredDataWithSyncFallback().subscribe({
      next: ({ accounts, transactions }) => {
        this.linkedAccounts = accounts.map((account) => this.mapLinkedAccount(account));
        this.storedTransactions = transactions;
        this.applyTransactions(transactions);
        this.isLoading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load transactions right now.';
        this.linkedAccounts = [];
        this.transactions = [];
        this.groupedTransactions = [];
        this.isLoading = false;
      },
    });
  }

  private fetchStoredDataWithSyncFallback() {
    return forkJoin({
      accounts: this.transactionsService.getBankAccounts(),
      transactions: this.transactionsService.getTransactions(),
    }).pipe(
      switchMap(({ accounts, transactions }) => {
        const hasStoredData = accounts.accounts.length > 0 || transactions.transactions.length > 0;
        if (hasStoredData) {
          return of({ accounts: accounts.accounts, transactions: transactions.transactions });
        }

        return this.transactionsService.getPlaidAccounts().pipe(
          switchMap((plaidAccounts) =>
            plaidAccounts.totalAccounts > 0
              ? this.syncAndRefetch()
              : of({ accounts: [], transactions: [] })
          ),
          catchError(() => this.syncAndRefetch())
        );
      }),
      catchError(() => this.syncAndRefetch())
    );
  }

  selectAllTransactions(): void {
    if (this.selectedAccountId === null && !this.isAccountLoading) {
      return;
    }

    this.selectedAccountId = null;
    this.errorMessage = '';
    this.applyTransactions(this.storedTransactions);
  }

  selectAccountTransactions(plaidAccountId: string): void {
    if (this.selectedAccountId === plaidAccountId || this.isAccountLoading) {
      return;
    }

    this.selectedAccountId = plaidAccountId;
    this.errorMessage = '';
    this.isAccountLoading = true;

    this.transactionsService.getTransactionsByAccount(plaidAccountId).subscribe({
      next: (response) => {
        this.applyTransactions(response.transactions);
        this.isAccountLoading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load transactions for this account right now.';
        this.isAccountLoading = false;
      },
    });
  }

  private syncAndRefetch() {
    return this.transactionsService.syncBankAccounts().pipe(
      catchError(() => of({ message: 'Bank account sync failed' })),
      switchMap(() =>
        this.transactionsService.syncTransactions().pipe(
          catchError(() => of({ message: 'Transaction sync failed' }))
        )
      ),
      switchMap(() =>
        forkJoin({
          accounts: this.transactionsService.getBankAccounts(),
          transactions: this.transactionsService.getTransactions(),
        })
      ),
      switchMap(({ accounts, transactions }) =>
        of({ accounts: accounts.accounts, transactions: transactions.transactions })
      )
    );
  }

  private applyTransactions(transactions: TransactionResponseDto[]): void {
    this.transactions = transactions.map((transaction) => this.mapTransaction(transaction));
    this.groupedTransactions = this.buildGroupedTransactions();
  }

  private mapLinkedAccount(account: BankAccountResponseDto): LinkedAccount {
    return {
      plaidAccountId: account.plaidAccountId,
      name: account.accountName || 'Linked Account',
      mask: this.formatMask(account.mask),
      type: account.institutionName || 'Linked institution',
      balance: account.balance ?? 0,
    };
  }

  private mapTransaction(transaction: TransactionResponseDto): TransactionItem {
    const direction = transaction.type?.toLowerCase() === 'credit' ? 'credit' : 'debit';
    const category = transaction.category || 'Uncategorized';
    const iconSeed = category.trim().charAt(0).toUpperCase();

    return {
      merchant: transaction.description || 'Transaction',
      date: transaction.transactionDate,
      amount: Math.abs(transaction.amount ?? 0),
      direction,
      category,
      categoryIcon: iconSeed || '$',
      accountName: transaction.accountName || transaction.institutionName || 'Linked Account',
      status: 'Posted',
    };
  }

  private formatMask(mask: string | null | undefined): string {
    if (!mask) {
      return '****';
    }

    const digits = mask.replace(/\D/g, '');
    if (!digits) {
      return mask;
    }

    const visible = digits.slice(-4);
    return `**** ${visible}`;
  }

  private buildGroupedTransactions() {
    const groups = new Map<string, TransactionItem[]>();

    for (const transaction of this.transactions) {
      const existing = groups.get(transaction.date) ?? [];
      existing.push(transaction);
      groups.set(transaction.date, existing);
    }

    return Array.from(groups.entries())
      .sort(([dateA], [dateB]) => dateB.localeCompare(dateA))
      .map(([date, items]) => ({
        date,
        total: items.reduce(
          (sum, item) => sum + (item.direction === 'credit' ? item.amount : -item.amount),
          0,
        ),
        items,
      }));
  }
}
