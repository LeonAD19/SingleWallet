import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { forkJoin } from 'rxjs';
import { TransactionsService, BankAccountResponseDto, TransactionResponseDto } from '../../services/transactions';

type AccountTab = 'credit-cards' | 'add-bank-card';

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
  readonly categoryColors: { [key: string]: string } = {
    'FOOD_AND_DRINK': '#8c7fd4',
    'ENTERTAINMENT': '#d678be',
    'TRANSPORTATION': '#9db34f',
    'SHOPPING': '#e8a5c7',
    'UTILITIES': '#6ba3d4',
    'TRANSFER': '#a8d5ba',
  };

  readonly tabs: Array<{ id: AccountTab; label: string }> = [
    { id: 'credit-cards', label: 'Credit Cards' },
    { id: 'add-bank-card', label: 'Add Bank/Card' },
  ];

  // Plaid-linked accounts (dynamic)
  accounts: BankAccountResponseDto[] = [];
  storedTransactions: TransactionResponseDto[] = [];
  isLoading = true;
  errorMessage = '';

  selectedMonth: Date = new Date();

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

  constructor(private readonly transactionsService: TransactionsService) {}

  ngOnInit(): void {
    this.loadData();
  }

  private loadData(): void {
    this.isLoading = true;
    this.errorMessage = '';
    
    forkJoin({
      accounts: this.transactionsService.getBankAccounts(),
      transactions: this.transactionsService.getTransactions(),
    }).subscribe({
      next: (response) => {
        this.accounts = response.accounts.accounts;
        this.storedTransactions = response.transactions.transactions;
        this.isLoading = false;
      },
      error: (err) => {
        this.errorMessage = 'Unable to load accounts and transactions.';
        this.accounts = [];
        this.storedTransactions = [];
        this.isLoading = false;
      },
    });
  }

  setActiveTab(tab: AccountTab): void {
    this.activeTab = tab;
  }

  get selectedMonthLabel(): string {
    return new Intl.DateTimeFormat('en-US', {
      month: 'long',
      year: 'numeric',
    }).format(this.selectedMonth);
  }

  previousMonth(): void {
    this.selectedMonth = new Date(this.selectedMonth.getFullYear(), this.selectedMonth.getMonth() - 1, 1);
  }

  nextMonth(): void {
    this.selectedMonth = new Date(this.selectedMonth.getFullYear(), this.selectedMonth.getMonth() + 1, 1);
  }

  get hasExpensesThisMonth(): boolean {
    return this.monthExpenses.length > 0;
  }

  private get monthExpenses(): TransactionResponseDto[] {
    const year = this.selectedMonth.getFullYear();
    const month = this.selectedMonth.getMonth() + 1;

    return this.storedTransactions.filter((t) => {
      const [tYear, tMonth] = t.transactionDate.split('-').map(Number);
      return tYear === year && tMonth === month && t.type?.toLowerCase() === 'debit';
    });
  }

  get totalBalance(): number {
    return this.accounts.reduce((sum, acc) => sum + (acc.balance ?? 0), 0);
  }

  get linkedAccountCount(): number {
    return this.accounts.length;
  }

  get moneyIn(): number {
    return this.storedTransactions
      .filter((t) => t.type?.toLowerCase() === 'credit')
      .reduce((sum, t) => sum + (t.amount ?? 0), 0);
  }

  get moneyOut(): number {
    return this.storedTransactions
      .filter((t) => t.type?.toLowerCase() === 'debit')
      .reduce((sum, t) => sum + Math.abs(t.amount ?? 0), 0);
  }

  get spendingCategories(): SpendingCategory[] {
    const categoryMap = new Map<string, number>();
    
    this.storedTransactions.forEach((t) => {
      if (t.type?.toLowerCase() === 'debit') {
        const category = (t.category || 'Other').toUpperCase().replace(/\s+/g, '_');
        categoryMap.set(category, (categoryMap.get(category) ?? 0) + Math.abs(t.amount ?? 0));
      }
    });

    return Array.from(categoryMap.entries())
      .map(([category, amount]) => ({
        label: category.replace(/_/g, ' '),
        amount,
        color: this.categoryColors[category] || '#9db34f',
      }))
      .sort((a, b) => b.amount - a.amount)
      .slice(0, 5);
  }

  get totalSpend(): number {
    return this.spendingCategories.reduce((sum, cat) => sum + cat.amount, 0);
  }

  get expenseTrend(): ExpensePoint[] {
    const year = this.selectedMonth.getFullYear();
    const month = this.selectedMonth.getMonth() + 1;
    const byDate = new Map<string, number>();

    for (const transaction of this.storedTransactions) {
      const [tYear, tMonth] = transaction.transactionDate.split('-').map(Number);
      
      if (tYear === year && tMonth === month) {
        const signedAmount = transaction.type?.toLowerCase() === 'credit' 
          ? transaction.amount 
          : -(transaction.amount ?? 0);
        byDate.set(transaction.transactionDate, (byDate.get(transaction.transactionDate) ?? 0) + signedAmount);
      }
    }

    return Array.from(byDate.entries())
      .sort(([dateA], [dateB]) => dateA.localeCompare(dateB))
      .map(([date, amount]) => ({
        label: this.formatDateLabel(date),
        amount,
      }));
  }

  get expenseSummary(): ExpenseSummaryItem[] {
    return this.storedTransactions
      .map((t) => ({
        merchant: t.description || 'Transaction',
        category: t.category || 'Uncategorized',
        date: t.transactionDate,
        amount: Math.abs(t.amount ?? 0),
        direction: (t.type?.toLowerCase() === 'credit' ? 'credit' : 'debit') as 'credit' | 'debit',
      }))
      .sort((a, b) => b.date.localeCompare(a.date))
      .slice(0, this.movementPreviewCount);
  }

  get movementCount(): number {
    return this.storedTransactions.length;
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

  private formatDateLabel(date: string): string {
    const [year, month, day] = date.split('-').map(Number);

    return new Intl.DateTimeFormat('en-US', {
      month: 'short',
      day: 'numeric',
      timeZone: 'UTC',
    }).format(new Date(Date.UTC(year, month - 1, day)));
  }
}
