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
  amount: number;
}

@Component({
  selector: 'app-accounts',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './accounts.html',
  styleUrl: './accounts.css',
})
export class AccountsComponent {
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

  readonly expenseTrend: ExpensePoint[] = [
    { label: 'Apr 4', amount: 6.85 },
    { label: 'Apr 5', amount: 425 },
    { label: 'Apr 6', amount: 46.49 },
    { label: 'Apr 7', amount: 78.22 },
  ];

  readonly expenseSummary: ExpenseSummaryItem[] = [
    { merchant: 'Travel Rewards Payment', category: 'Credit Card Payment', amount: 425 },
    { merchant: 'Electricity Bill', category: 'Utilities', amount: 36.5 },
    { merchant: 'Netflix Subscription', category: 'Entertainment', amount: 9.99 },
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

  get expenseSummaryTotal(): number {
    return this.expenseSummary.reduce((sum, item) => sum + item.amount, 0);
  }

  get expensePolylinePoints(): string {
    const width = 340;
    const height = 130;
    const padX = 16;
    const padY = 16;
    const usableW = width - padX * 2;
    const usableH = height - padY * 2;
    const max = Math.max(...this.expenseTrend.map((point) => point.amount), 1);
    const step = this.expenseTrend.length > 1 ? usableW / (this.expenseTrend.length - 1) : 0;

    return this.expenseTrend
      .map((point, index) => {
        const x = padX + (step * index);
        const y = padY + ((1 - point.amount / max) * usableH);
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
}
