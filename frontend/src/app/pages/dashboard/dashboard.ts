import { Component, NgZone, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Observable, Subject, forkJoin, of, throwError } from 'rxjs';
import { catchError, finalize, map, switchMap, takeUntil, tap } from 'rxjs/operators';
import {
  BankAccountResponseDto,
  TransactionResponseDto,
  TransactionsService,
} from '../../services/transactions';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class DashboardComponent implements OnInit, OnDestroy {
  userName: string = '';
  linkedAccountsCount = 0;
  totalBalance = 0;
  hasLinkedPlaidItem = false;
  isConnectingPlaid = false;
  syncMessage = '';
  syncError = '';
  syncDebugDetail = '';
  firstAccount: BankAccountResponseDto | null = null;
  private readonly destroy$ = new Subject<void>();

  transactions: Array<{ name: string; date: string; amount: number; type: 'credit' | 'debit' }> = [];

  monthlyExpenses: Array<{ month: string; amount: number }> = [];

  get maxExpense(): number {
    const max = Math.max(...this.monthlyExpenses.map((expense) => expense.amount), 0);
    return max > 0 ? max : 1;
  }

  barHeight(amount: number): number {
    if (amount <= 0) {
      return 0;
    }

    return Math.round((amount / this.maxExpense) * 100);
  }

  constructor(
    private readonly transactionsService: TransactionsService,
    private readonly ngZone: NgZone
  ) {
    const email = localStorage.getItem('userEmail') || '';
    this.userName = email.split('@')[0] || 'User';
    this.userName = this.userName.charAt(0).toUpperCase() + this.userName.slice(1);
  }

  ngOnInit(): void {
    this.isConnectingPlaid = false;
    this.loadDashboardData();
    this.loadPlaidConnectionState();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  get today(): string {
    return new Date().toLocaleDateString('en-US', { month: 'long', day: 'numeric', year: 'numeric' });
  }

  get currentTime(): string {
    return new Date().toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' });
  }

  connectToPlaid(): void {
    if (this.isConnectingPlaid) {
      return;
    }

    this.isConnectingPlaid = true;
    this.syncMessage = '';
    this.syncError = '';
    this.syncDebugDetail = '';

    this.withStage('plaid-accounts-check', this.transactionsService.getPlaidAccounts())
      .pipe(
        tap((plaidAccounts) => {
          this.hasLinkedPlaidItem = plaidAccounts.totalAccounts > 0;
        }),
        switchMap((plaidAccounts) => {
          if (plaidAccounts.totalAccounts > 0) {
            return this.runSyncAndRefresh().pipe(
              map((data) => ({ data, successMessage: 'Plaid data synced.' }))
            );
          }

          return this.withStage('create-link-token', this.transactionsService.createLinkToken()).pipe(
            switchMap(({ linkToken }) => this.withStage('plaid-link', this.openPlaidLink(linkToken))),
            switchMap(({ publicToken, institutionId, institutionName }) =>
              this.withStage(
                'exchange-public-token',
                this.transactionsService.exchangePublicToken({
                  publicToken,
                  institutionId,
                  institutionName,
                })
              )
            ),
            switchMap(() => this.runSyncAndRefresh()),
            map((data) => ({ data, successMessage: 'Plaid connected and synced.' }))
          );
        }),
        catchError((error) => {
          const stageError = this.toStageError('plaid-connect-flow', error);
          this.syncError = `Failed at ${stageError.stage}.`;
          this.syncDebugDetail = stageError.message;
          return of(null);
        }),
        takeUntil(this.destroy$),
        finalize(() => {
          this.isConnectingPlaid = false;
        })
      )
      .subscribe((result) => {
        if (!result) {
          return;
        }

        const { data, successMessage } = result;
        this.applyDashboardData(data.accounts.accounts, data.transactions.transactions);
        this.hasLinkedPlaidItem = this.linkedAccountsCount > 0 || this.hasLinkedPlaidItem;
        this.syncMessage = successMessage;
      });
  }

  private loadDashboardData(): void {
    this.fetchDashboardData()
      .pipe(
        catchError((error) => {
          const stageError = this.toStageError('initial-read', error);
          this.syncError = `Failed at ${stageError.stage}.`;
          this.syncDebugDetail = stageError.message;
          return of({
            accounts: { accounts: [], totalAccounts: 0 },
            transactions: { transactions: [], totalTransactions: 0 },
          });
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(({ accounts, transactions }) => {
        this.applyDashboardData(accounts.accounts, transactions.transactions);
      });
  }

  private loadPlaidConnectionState(): void {
    this.withStage('plaid-accounts-check', this.transactionsService.getPlaidAccounts())
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (response) => {
          this.hasLinkedPlaidItem = response.totalAccounts > 0;
        },
        error: () => {
          this.hasLinkedPlaidItem = this.linkedAccountsCount > 0;
        },
      });
  }

  private fetchDashboardData() {
    return forkJoin({
      accounts: this.withStage('bank-accounts-read', this.transactionsService.getBankAccounts()),
      transactions: this.withStage('transactions-read', this.transactionsService.getTransactions()),
    });
  }

  private runSyncAndRefresh() {
    return this.withStage('bank-accounts-sync', this.transactionsService.syncBankAccounts()).pipe(
      switchMap(() => this.withStage('transactions-sync', this.transactionsService.syncTransactions())),
      switchMap(() => this.withStage('read-stored-data', this.fetchDashboardData()))
    );
  }

  private withStage<T>(stage: string, source: Observable<T>): Observable<T> {
    return source.pipe(catchError((error) => throwError(() => this.toStageError(stage, error))));
  }

  private toStageError(
    fallbackStage: string,
    error: unknown
  ): { stage: string; message: string } {
    if (this.isStageError(error)) {
      return error;
    }

    return {
      stage: fallbackStage,
      message: this.extractErrorMessage(error),
    };
  }

  private isStageError(error: unknown): error is { stage: string; message: string } {
    return (
      typeof error === 'object' &&
      error !== null &&
      'stage' in error &&
      'message' in error &&
      typeof (error as { stage: unknown }).stage === 'string' &&
      typeof (error as { message: unknown }).message === 'string'
    );
  }

  private extractErrorMessage(error: unknown): string {
    if (error instanceof Error) {
      return error.message;
    }

    if (typeof error === 'object' && error !== null && 'message' in error) {
      const message = (error as { message?: unknown }).message;
      if (typeof message === 'string' && message.trim().length > 0) {
        return message;
      }
    }

    return 'Unknown error';
  }

  private applyDashboardData(
    accounts: BankAccountResponseDto[],
    transactions: TransactionResponseDto[]
  ): void {
    this.linkedAccountsCount = accounts.length;
    this.totalBalance = accounts.reduce((sum, account) => sum + (account.balance ?? 0), 0);
    this.firstAccount = accounts.length > 0 ? accounts[0] : null;
    this.monthlyExpenses = this.buildMonthlyExpenses(transactions);

    this.transactions = transactions.slice(0, 5).map((transaction) => {
      const type = transaction.type?.toLowerCase() === 'credit' ? 'credit' : 'debit';
      return {
        name: transaction.description || 'Transaction',
        date: this.formatDisplayDate(transaction.transactionDate),
        amount: Math.abs(transaction.amount ?? 0),
        type,
      };
    });
  }

  private buildMonthlyExpenses(
    transactions: TransactionResponseDto[]
  ): Array<{ month: string; amount: number }> {
    const now = new Date();
    const months: Array<{ key: string; month: string; amount: number }> = [];

    for (let index = 3; index >= 0; index--) {
      const date = new Date(now.getFullYear(), now.getMonth() - index, 1);
      const key = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`;
      months.push({
        key,
        month: date.toLocaleString('en-US', { month: 'short' }),
        amount: 0,
      });
    }

    const totalsByMonth = new Map<string, number>();
    for (const transaction of transactions) {
      const date = new Date(transaction.transactionDate);
      if (Number.isNaN(date.getTime())) {
        continue;
      }

      const isDebit =
        transaction.type?.toLowerCase() === 'debit' || (transaction.amount ?? 0) > 0;
      if (!isDebit) {
        continue;
      }

      const monthKey = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`;
      const running = totalsByMonth.get(monthKey) ?? 0;
      totalsByMonth.set(monthKey, running + Math.abs(transaction.amount ?? 0));
    }

    return months.map((month) => ({
      month: month.month,
      amount: totalsByMonth.get(month.key) ?? 0,
    }));
  }

  private formatDisplayDate(isoDate: string): string {
    const date = new Date(isoDate);
    if (Number.isNaN(date.getTime())) {
      return isoDate;
    }

    return date.toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric',
    });
  }

  private openPlaidLink(
    linkToken: string
  ): Observable<{ publicToken: string; institutionId: string; institutionName: string }> {
    return new Observable((observer) => {
      const openHandler = () => {
        const plaid = (window as Window & { Plaid?: { create: (config: unknown) => { open: () => void } } }).Plaid;
        if (!plaid) {
          observer.error(new Error('Plaid Link unavailable'));
          return;
        }

        const handler = plaid.create({
          token: linkToken,
          onSuccess: (
            publicToken: string,
            metadata: { institution?: { institution_id?: string; name?: string } }
          ) => {
            this.ngZone.run(() => {
              observer.next({
                publicToken,
                institutionId: metadata?.institution?.institution_id || 'unknown_institution',
                institutionName: metadata?.institution?.name || 'Unknown Institution',
              });
              observer.complete();
            });
          },
          onExit: () => {
            this.ngZone.run(() => {
              observer.error(new Error('Plaid Link closed'));
            });
          },
        });

        handler.open();
      };

      this.loadPlaidScript()
        .then(() => openHandler())
        .catch((error) => observer.error(error));
    });
  }

  private loadPlaidScript(): Promise<void> {
    const plaidWindow = window as Window & { Plaid?: unknown };
    if (plaidWindow.Plaid) {
      return Promise.resolve();
    }

    return new Promise((resolve, reject) => {
      const script = document.createElement('script');
      script.src = 'https://cdn.plaid.com/link/v2/stable/link-initialize.js';
      script.async = true;
      script.onload = () => resolve();
      script.onerror = () => reject(new Error('Plaid script load failed'));
      document.body.appendChild(script);
    });
  }
}
