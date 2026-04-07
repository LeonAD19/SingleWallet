import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';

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
export class AccountsComponent {
  readonly movementPreviewCount = 3;

  readonly tabs: Array<{ id: AccountTab; label: string }> = [
    { id: 'credit-cards', label: 'Credit Cards' },
    { id: 'add-bank-card', label: 'Add Bank/Card' },
  ];

  readonly cards: LinkedCard[] = [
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

  readonly spendingCategories: SpendingCategory[] = [
    { label: 'Shopping', amount: 1245, color: '#d678be' },
    { label: 'Food & Drinks', amount: 350, color: '#8c7fd4' },
    { label: 'Transport', amount: 200, color: '#9db34f' },
  ];

  readonly moneyMovements: MoneyMovement[] = [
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

  readonly moneyIn = 7198.9;
  readonly moneyOut = 478.34;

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

  get totalBalance(): number {
    return this.cards.reduce((sum, card) => sum + card.balance, 0);
  }

  get linkedAccountCount(): number {
    return this.cards.length;
  }

  get totalSpend(): number {
    return this.spendingCategories.reduce((sum, category) => sum + category.amount, 0);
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

  private formatDateLabel(date: string): string {
    const [year, month, day] = date.split('-').map(Number);

    return new Intl.DateTimeFormat('en-US', {
      month: 'short',
      day: 'numeric',
      timeZone: 'UTC',
    }).format(new Date(Date.UTC(year, month - 1, day)));
  }
}
