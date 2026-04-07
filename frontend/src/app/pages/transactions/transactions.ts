import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';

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
export class TransactionsComponent {
  readonly tabs = ['All', 'Receipts'];

  readonly linkedAccounts: LinkedAccount[] = [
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

  readonly transactions: TransactionItem[] = [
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

  readonly groupedTransactions = this.buildGroupedTransactions();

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
