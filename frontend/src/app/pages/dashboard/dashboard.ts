import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [RouterLink, CommonModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class DashboardComponent {
  userName: string = '';

  transactions = [
    { name: 'Dayforce', date: 'Mar 10, 2026', amount: 6398.90, type: 'credit' },
    { name: 'Netflix Subscription', date: 'Mar 11, 2026', amount: -9.99, type: 'debit' },
    { name: 'Electricity Bill', date: 'Mar 10, 2026', amount: -36.50, type: 'debit' },
  ];

  monthlyExpenses = [
    { month: 'Dec', amount: 1240 },
    { month: 'Jan', amount: 980 },
    { month: 'Feb', amount: 1560 },
    { month: 'Mar', amount: 820 },
  ];

  get maxExpense(): number {
    return Math.max(...this.monthlyExpenses.map(e => e.amount));
  }

  barHeight(amount: number): number {
    return Math.round((amount / this.maxExpense) * 100);
  }

  constructor() {
    const email = localStorage.getItem('userEmail') || '';
    this.userName = email.split('@')[0] || 'User';
    this.userName = this.userName.charAt(0).toUpperCase() + this.userName.slice(1);
  }

  get today(): string {
    return new Date().toLocaleDateString('en-US', { month: 'long', day: 'numeric', year: 'numeric' });
  }

  get currentTime(): string {
    return new Date().toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' });
  }
}
