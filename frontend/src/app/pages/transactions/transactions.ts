import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { Accounts, StoredBankAccount, StoredTransaction } from '../../services/accounts';
import { finalize, forkJoin, Observable, of, switchMap } from 'rxjs';

interface LinkedAccount {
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

  readonly defaultLinkedAccounts: LinkedAccount[] = [
    {
      name: 'Chase Checking',
      mask: '**** 4821',
      type: 'Primary checking',
      balance: 5678.9,
    },
    {
      name: 'Wells Fargo High Yield Savings',
      mask: '**** 9302',
      type: 'Savings account',
      balance: 6398.9,
    },
    {
      name: 'Bank of America Travel Rewards',
      mask: '**** 1157',
      type: 'Credit card',
      balance: 10345.9,
    },
  ];

  readonly defaultTransactions: TransactionItem[] = [
    {
      merchant: 'Netflix Subscription',
      date: '2026-04-06',
      amount: 9.99,
      direction: 'debit',
      category: 'Entertainment',
      categoryIcon: '▶',
      accountName: 'Bank of America Travel Rewards',
      status: 'Posted',
    },
    {
      merchant: 'Electricity Bill',
      date: '2026-04-06',
      amount: 36.5,
      direction: 'debit',
      category: 'Utilities',
      categoryIcon: '⚡',
      accountName: 'Chase Checking',
      status: 'Auto-pay',
    },
    {
      merchant: 'Dayforce',
      date: '2026-04-05',
      amount: 6398.9,
      direction: 'credit',
      category: 'Payroll',
      categoryIcon: '$',
      accountName: 'Wells Fargo High Yield Savings',
      status: 'Cleared',
    },
    {
      merchant: 'Travel Rewards Payment',
      date: '2026-04-05',
      amount: 425,
      direction: 'debit',
      category: 'Credit Card Payment',
      categoryIcon: 'C',
      accountName: 'Chase Checking',
      status: 'Scheduled',
    },
    {
      merchant: 'Emergency Fund Transfer',
      date: '2026-04-04',
      amount: 800,
      direction: 'credit',
      category: 'Internal Transfer',
      categoryIcon: '⇄',
      accountName: 'Wells Fargo High Yield Savings',
      status: 'Completed',
    },
    {
      merchant: 'Coffee Break',
      date: '2026-04-04',
      amount: 6.85,
      direction: 'debit',
      category: 'Dining',
      categoryIcon: '☕',
      accountName: 'Chase Checking',
      status: 'Posted',
    },
  ];

  linkedAccounts: LinkedAccount[] = [...this.defaultLinkedAccounts];
  transactions: TransactionItem[] = [...this.defaultTransactions];

  isLoading = false;
  isSyncing = false;
  statusMessage = '';
  statusKind: 'none' | 'info' | 'warning' | 'error' = 'none';
  syncMessage = '';
  private pendingUiGuard: ReturnType<typeof setTimeout> | null = null;

  constructor(private accountsService: Accounts) {}

  ngOnInit(): void {
    this.loadTransactions(false);
  }

  get groupedTransactions() {
    return this.buildGroupedTransactions();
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

  syncFromPlaid(): void {
    this.loadTransactions(true);
  }

  private loadTransactions(syncBeforeFetch: boolean): void {
    if (syncBeforeFetch) {
      this.isSyncing = true;
      this.syncMessage = '';
    }

    this.isLoading = true;
    this.statusMessage = '';
    this.statusKind = 'none';

    if (this.pendingUiGuard) {
      clearTimeout(this.pendingUiGuard);
    }

    // Final safety net: never leave the page in loading state forever.
    this.pendingUiGuard = setTimeout(() => {
      if (this.isLoading || this.isSyncing) {
        this.isLoading = false;
        this.isSyncing = false;
        this.setStatus('error', 'Request timed out in UI. Please try again.');
      }
    }, 15000);

    const sync$: Observable<unknown> = syncBeforeFetch
      ? this.accountsService.syncBankAccounts().pipe(
          switchMap(() => this.accountsService.syncTransactions()),
        )
      : of(null);

    sync$
      .pipe(
        switchMap(() =>
          forkJoin({
            accounts: this.accountsService.getStoredBankAccounts(),
            transactions: this.accountsService.getStoredTransactions(),
          }),
        ),
        finalize(() => {
          if (this.pendingUiGuard) {
            clearTimeout(this.pendingUiGuard);
            this.pendingUiGuard = null;
          }
          this.isLoading = false;
          this.isSyncing = false;
        }),
      )
      .subscribe({
        next: ({ accounts, transactions }) => {
          const accountRows = accounts?.accounts ?? [];
          const transactionRows = transactions?.transactions ?? [];

          // Always replace local placeholders with backend-derived rows, even when empty.
          this.linkedAccounts = accountRows.map((account) => this.toLinkedAccount(account));
          this.transactions = transactionRows.map((txn) => this.toTransactionItem(txn));

          if (!accountRows.length && !transactionRows.length) {
            this.setStatus(
              'warning',
              'No stored transactions found yet. Sync your linked Plaid accounts first.',
            );
          }

          if (syncBeforeFetch && (accountRows.length || transactionRows.length)) {
            this.syncMessage = 'Transactions refreshed from backend.';
          }
        },
        error: (error) => {
          this.setStatusForError(error);
          this.linkedAccounts = [...this.defaultLinkedAccounts];
          this.transactions = [...this.defaultTransactions];
        },
      });
  }

  private setStatus(
    kind: 'none' | 'info' | 'warning' | 'error',
    message: string,
  ): void {
    this.statusKind = kind;
    this.statusMessage = message;
  }

  private setStatusForError(error: unknown): void {
    const status = (error as { status?: number })?.status;
    const isTimeout = (error as { name?: string })?.name === 'TimeoutError';

    if (status === 401 || status === 403) {
      this.setStatus('error', 'Session expired or not logged in. Please log in again.');
      return;
    }

    if (status === 0 || isTimeout) {
      this.setStatus('error', 'Backend unreachable or timed out. Please verify backend is running on port 8080.');
      return;
    }

    this.setStatus('error', 'Unable to load transactions right now. Showing local preview data.');
  }

  private toLinkedAccount(account: StoredBankAccount): LinkedAccount {
    const mask = account.mask ? account.mask.toString().slice(-4) : '----';

    return {
      name: `${account.institutionName || 'Linked Bank'} ${account.accountName || ''}`.trim(),
      mask: `**** ${mask}`,
      type: account.accountName || 'Bank account',
      balance: account.balance ?? 0,
    };
  }

  private toTransactionItem(txn: StoredTransaction): TransactionItem {
    const direction = txn.type === 'credit' || (txn.type !== 'debit' && (txn.amount ?? 0) < 0)
      ? 'credit'
      : 'debit';

    return {
      merchant: txn.description || 'Transaction',
      date: txn.transactionDate,
      amount: Math.abs(txn.amount ?? 0),
      direction,
      category: txn.category || 'Other',
      categoryIcon: this.iconForCategory(txn.category),
      accountName: txn.accountName || 'Linked account',
      status: 'Posted',
    };
  }

  private iconForCategory(category: string | undefined): string {
    const normalized = (category || '').toLowerCase();

    if (normalized.includes('food') || normalized.includes('dining')) {
      return '☕';
    }

    if (normalized.includes('transport') || normalized.includes('travel')) {
      return '✈';
    }

    if (normalized.includes('payroll') || normalized.includes('income')) {
      return '$';
    }

    if (normalized.includes('utility')) {
      return '⚡';
    }

    return '•';
  }

  private buildGroupedTransactions() {
    const groups = new Map<string, TransactionItem[]>();

    for (const transaction of this.transactions) {
      const existing = groups.get(transaction.date) ?? [];
      existing.push(transaction);
      groups.set(transaction.date, existing);
    }

    return Array.from(groups.entries()).map(([date, items]) => ({
      date,
      total: items.reduce(
        (sum, item) => sum + (item.direction === 'credit' ? item.amount : -item.amount),
        0,
      ),
      items,
    }));
  }
}
