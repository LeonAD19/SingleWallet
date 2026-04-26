import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import {
  Accounts,
  StoredBankAccount,
  StoredTransaction,
} from '../../services/accounts';
import { finalize, forkJoin, Observable, of, switchMap } from 'rxjs';

type AccountTab = 'credit-cards' | 'add-bank-card';

interface LinkedCard {
  name: string;
  number: string;
  network: string;
  description: string;
  balance: number;
  background: string;
}

interface SpendingCategory {
  label: string;
  amount: number;
  color: string;
}

interface ExpensePoint {
  label: string;
  amount: number;
}

interface ExpenseSummaryItem {
  merchant: string;
  category: string;
  date: string;
  amount: number;
  direction: 'credit' | 'debit';
}

interface MoneyMovement {
  merchant: string;
  date: string;
  amount: number;
  direction: 'credit' | 'debit';
  category: string;
}

@Component({
  selector: 'app-accounts',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './accounts.html',
  styleUrl: './accounts.css',
})
export class AccountsComponent implements OnInit {
  readonly movementPreviewCount = 3;

  readonly tabs: Array<{ id: AccountTab; label: string }> = [
    { id: 'credit-cards', label: 'Credit Cards' },
    { id: 'add-bank-card', label: 'Add Bank/Card' },
  ];

  readonly defaultCards: LinkedCard[] = [
    {
      name: 'Chase Checking',
      number: '1234 5678 3456 8901',
      network: 'VISA',
      description: 'Primary checking · **** 4821',
      balance: 5678.9,
      background: 'linear-gradient(135deg, #073f47 0%, #0f9ba8 100%)',
    },
    {
      name: 'Wells Fargo Savings',
      number: '1234 5678 3456 4567',
      network: 'VISA',
      description: 'High yield savings · **** 9302',
      balance: 6398.9,
      background: 'linear-gradient(135deg, #0d0a57 0%, #5752a5 100%)',
    },
    {
      name: 'Bank of America Rewards',
      number: '1234 5678 3456 9012',
      network: 'VISA',
      description: 'Travel rewards · **** 1157',
      balance: 10345.9,
      background: 'linear-gradient(135deg, #68150d 0%, #d86b56 100%)',
    },
  ];

  readonly defaultMovements: MoneyMovement[] = [
    {
      merchant: 'Netflix Subscription',
      date: '2026-04-06',
      amount: 9.99,
      direction: 'debit',
      category: 'Entertainment',
    },
    {
      merchant: 'Electricity Bill',
      date: '2026-04-06',
      amount: 36.5,
      direction: 'debit',
      category: 'Utilities',
    },
    {
      merchant: 'Dayforce',
      date: '2026-04-05',
      amount: 6398.9,
      direction: 'credit',
      category: 'Payroll',
    },
    {
      merchant: 'Travel Rewards Payment',
      date: '2026-04-05',
      amount: 425,
      direction: 'debit',
      category: 'Credit Card Payment',
    },
    {
      merchant: 'Emergency Fund Transfer',
      date: '2026-04-04',
      amount: 800,
      direction: 'credit',
      category: 'Internal Transfer',
    },
    {
      merchant: 'Coffee Break',
      date: '2026-04-04',
      amount: 6.85,
      direction: 'debit',
      category: 'Dining',
    },
  ];

  cards: LinkedCard[] = [...this.defaultCards];
  moneyMovements: MoneyMovement[] = [...this.defaultMovements];
  institutions: string[] = [];

  isLoading = false;
  isSyncing = false;
  statusMessage = '';
  statusKind: 'none' | 'info' | 'warning' | 'error' = 'none';
  syncMessage = '';

  readonly todayLabel = new Intl.DateTimeFormat('en-US', {
    month: 'long',
    day: 'numeric',
    year: 'numeric',
  }).format(new Date());

  readonly currentTimeLabel = new Intl.DateTimeFormat('en-US', {
    hour: 'numeric',
    minute: '2-digit',
  }).format(new Date());

  activeTab: AccountTab = 'credit-cards';

  constructor(private accountsService: Accounts) {}

  ngOnInit(): void {
    this.loadPlaidSnapshot(false);
  }

  get totalBalance(): number {
    return this.cards.reduce((sum, card) => sum + card.balance, 0);
  }

  get linkedAccountCount(): number {
    return this.cards.length;
  }

  get totalSpend(): number {
    return this.spendingCategories.reduce((sum, category) => sum + category.amount, 0);
  }

  get spendingCategories(): SpendingCategory[] {
    const categoryTotals = new Map<string, number>();
    const colors = ['#d678be', '#8c7fd4', '#9db34f', '#4ea8de', '#f4a261', '#e76f51'];

    for (const movement of this.moneyMovements) {
      if (movement.direction === 'debit') {
        const category = movement.category || 'Other';
        categoryTotals.set(category, (categoryTotals.get(category) ?? 0) + movement.amount);
      }
    }

    const topCategories = Array.from(categoryTotals.entries())
      .sort((a, b) => b[1] - a[1])
      .slice(0, 3);

    if (!topCategories.length) {
      return [
        { label: 'No spend yet', amount: 0, color: '#d1d5db' },
      ];
    }

    return topCategories.map(([label, amount], index) => ({
      label,
      amount,
      color: colors[index % colors.length],
    }));
  }

  get expenseTrend(): ExpensePoint[] {
    const byDate = new Map<string, number>();

    for (const movement of this.moneyMovements) {
      const signedAmount = movement.direction === 'credit' ? movement.amount : -movement.amount;
      byDate.set(movement.date, (byDate.get(movement.date) ?? 0) + signedAmount);
    }

    return Array.from(byDate.entries())
      .sort(([dateA], [dateB]) => dateA.localeCompare(dateB))
      .map(([date, amount]) => ({
        label: this.formatDateLabel(date),
        amount,
      }));
  }

  get expenseSummary(): ExpenseSummaryItem[] {
    return [...this.moneyMovements]
      .sort((a, b) => b.date.localeCompare(a.date) || b.amount - a.amount)
      .slice(0, this.movementPreviewCount)
      .map((movement) => ({
        merchant: movement.merchant,
        category: movement.category,
        date: movement.date,
        amount: movement.amount,
        direction: movement.direction,
      }));
  }

  get movementCount(): number {
    return this.moneyMovements.length;
  }

  get expenseSummaryTotal(): number {
    return this.expenseSummary.reduce(
      (sum, item) => sum + (item.direction === 'credit' ? item.amount : -item.amount),
      0,
    );
  }

  get expensePolylinePoints(): string {
    const width = 340;
    const height = 130;
    const padX = 16;
    const padY = 16;
    const usableW = width - padX * 2;
    const usableH = height - padY * 2;
    const values = this.expenseTrend.map((point) => point.amount);
    const max = Math.max(...values, 0);
    const min = Math.min(...values, 0);
    const range = Math.max(max - min, 1);
    const step = this.expenseTrend.length > 1 ? usableW / (this.expenseTrend.length - 1) : 0;

    return this.expenseTrend
      .map((point, index) => {
        const x = padX + (step * index);
        const y = padY + ((max - point.amount) / range * usableH);
        return `${x},${y}`;
      })
      .join(' ');
  }

  get chartGradient(): string {
    const total = this.totalSpend || 1;
    let start = 0;

    const segments = this.spendingCategories.map((category) => {
      const percentage = (category.amount / total) * 100;
      const segment = `${category.color} ${start}% ${start + percentage}%`;
      start += percentage;
      return segment;
    });

    return `conic-gradient(${segments.join(', ')})`;
  }

  setActiveTab(tab: AccountTab): void {
    this.activeTab = tab;
  }

  syncFromPlaid(): void {
    this.loadPlaidSnapshot(true);
  }

  private loadPlaidSnapshot(syncBeforeFetch: boolean): void {
    if (syncBeforeFetch) {
      this.isSyncing = true;
      this.syncMessage = '';
    }

    this.isLoading = true;
    this.statusMessage = '';
    this.statusKind = 'none';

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
            institutions: this.accountsService.getLinkedInstitutions(),
          }),
        ),
        finalize(() => {
          this.isLoading = false;
          this.isSyncing = false;
        }),
      )
      .subscribe({
        next: ({ accounts, transactions, institutions }) => {
          const accountRows = accounts?.accounts ?? [];
          const transactionRows = transactions?.transactions ?? [];
          const linkedInstitutions = institutions?.institutions ?? [];

          this.cards = accountRows.map((account, index) => this.toLinkedCard(account, index));
          this.moneyMovements = transactionRows.map((txn) => this.toMoneyMovement(txn));

          this.institutions = linkedInstitutions
            .filter((institution) => institution.isActive)
            .map((institution) => institution.institutionName);

          if (!accountRows.length && !transactionRows.length) {
            this.setStatus('warning', 'No synced Plaid data found yet. Link a bank first, then click Sync Plaid Data.');
          }

          if (syncBeforeFetch && (accountRows.length || transactionRows.length)) {
            this.syncMessage = 'Plaid data synced and loaded from backend.';
          }
        },
        error: (error) => {
          this.setStatusForError(error);
          this.cards = [...this.defaultCards];
          this.moneyMovements = [...this.defaultMovements];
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

    this.setStatus('error', 'Unable to load Plaid account data right now. Showing local preview data.');
  }

  private toLinkedCard(account: StoredBankAccount, index: number): LinkedCard {
    const gradients = [
      'linear-gradient(135deg, #073f47 0%, #0f9ba8 100%)',
      'linear-gradient(135deg, #0d0a57 0%, #5752a5 100%)',
      'linear-gradient(135deg, #68150d 0%, #d86b56 100%)',
      'linear-gradient(135deg, #113b1f 0%, #44a169 100%)',
    ];

    const mask = account.mask ? account.mask.toString().slice(-4) : '----';
    const institution = account.institutionName || 'Linked Bank';

    return {
      name: `${institution} ${account.accountName || ''}`.trim(),
      number: `**** **** **** ${mask}`,
      network: (account.currency || 'USD').toUpperCase(),
      description: `${account.accountName || 'Account'} · **** ${mask}`,
      balance: account.balance ?? 0,
      background: gradients[index % gradients.length],
    };
  }

  private toMoneyMovement(txn: StoredTransaction): MoneyMovement {
    const amount = Math.abs(txn.amount ?? 0);
    const direction = txn.type === 'credit' || (txn.type !== 'debit' && (txn.amount ?? 0) < 0)
      ? 'credit'
      : 'debit';

    return {
      merchant: txn.description || 'Transaction',
      date: txn.transactionDate,
      amount,
      direction,
      category: txn.category || 'Other',
    };
  }

  private formatDateLabel(date: string): string {
    const [year, month, day] = date.split('-').map(Number);

    return new Intl.DateTimeFormat('en-US', {
      month: 'short',
      day: 'numeric',
      timeZone: 'UTC',
    }).format(new Date(Date.UTC(year, month - 1, day)));
  }
}
