import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable, forkJoin, of, throwError } from 'rxjs';
import { catchError, finalize, switchMap } from 'rxjs/operators';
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

type AmountSortMode = 'default' | 'amount_desc' | 'amount_asc';

@Component({
  selector: 'app-transactions',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './transactions.html',
  styleUrl: './transactions.css',
})
export class TransactionsComponent implements OnInit {
  readonly tabs = ['All', 'Receipts'];

  linkedAccounts: LinkedAccount[] = [];
  transactions: TransactionItem[] = [];
  groupedTransactions: Array<{ date: string; total: number; items: TransactionItem[] }> = [];
  searchQuery = '';
  sortMode: AmountSortMode = 'default';
  selectedAccountId: string | null = null;
  isAccountLoading = false;
  isSyncingPlaid = false;
  isLoading = true;
  errorMessage = '';
  syncMessage = '';
  debugFailureStage = '';
  debugFailureDetail = '';
  private storedTransactions: TransactionResponseDto[] = [];
  private activeTransactions: TransactionResponseDto[] = [];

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
    this.syncMessage = '';
    this.debugFailureStage = '';
    this.debugFailureDetail = '';
    this.selectedAccountId = null;

    this.fetchStoredDataWithSyncFallback().subscribe({
      next: ({ accounts, transactions }) => {
        this.linkedAccounts = accounts.map((account) => this.mapLinkedAccount(account));
        this.storedTransactions = transactions;
        this.activeTransactions = transactions;
        this.applyTransactions(transactions, false);
        this.isLoading = false;
      },
      error: (error) => {
        const stageError = this.toStageError('transactions-load', error);
        this.errorMessage = `Unable to load transactions right now (failed at ${stageError.stage}).`;
        this.debugFailureStage = stageError.stage;
        this.debugFailureDetail = stageError.message;
        this.linkedAccounts = [];
        this.transactions = [];
        this.groupedTransactions = [];
        this.isLoading = false;
      },
    });
  }

  private fetchStoredDataWithSyncFallback() {
    return forkJoin({
      accounts: this.withStage('bank-accounts-read', this.transactionsService.getBankAccounts()),
      transactions: this.withStage('transactions-read', this.transactionsService.getTransactions()),
    }).pipe(
      switchMap(({ accounts, transactions }) => {
        const hasStoredData = accounts.accounts.length > 0 || transactions.transactions.length > 0;
        if (hasStoredData) {
          return of({ accounts: accounts.accounts, transactions: transactions.transactions });
        }

        return this.withStage('plaid-accounts-check', this.transactionsService.getPlaidAccounts()).pipe(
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
    this.activeTransactions = this.storedTransactions;
    this.rebuildView();
  }

  cycleSortMode(): void {
    if (this.sortMode === 'default') {
      this.sortMode = 'amount_desc';
    } else if (this.sortMode === 'amount_desc') {
      this.sortMode = 'amount_asc';
    } else {
      this.sortMode = 'default';
    }

    this.rebuildView();
  }

  get sortButtonLabel(): string {
    if (this.sortMode === 'amount_desc') {
      return 'Sort: Highest';
    }
    if (this.sortMode === 'amount_asc') {
      return 'Sort: Lowest';
    }
    return 'Sort';
  }

  syncPlaidTransactions(showStatus: boolean = true): void {
    if (this.isSyncingPlaid) {
      return;
    }

    this.isSyncingPlaid = true;
    if (showStatus) {
      this.syncMessage = '';
    }
    this.errorMessage = '';
    this.debugFailureStage = '';
    this.debugFailureDetail = '';

    this.syncAndRefetch()
      .pipe(
        finalize(() => {
          this.isSyncingPlaid = false;
        })
      )
      .subscribe({
        next: ({ accounts, transactions }) => {
          this.selectedAccountId = null;
          this.linkedAccounts = accounts.map((account) => this.mapLinkedAccount(account));
          this.storedTransactions = transactions;
          this.activeTransactions = transactions;
          this.applyTransactions(transactions, false);
          if (showStatus) {
            this.syncMessage = 'Plaid transactions synced.';
          }
        },
        error: (error) => {
          const stageError = this.toStageError('transactions-sync', error);
          this.errorMessage = `Unable to sync Plaid transactions (failed at ${stageError.stage}).`;
          this.debugFailureStage = stageError.stage;
          this.debugFailureDetail = stageError.message;
        },
      });
  }

  selectAccountTransactions(plaidAccountId: string): void {
    if (this.selectedAccountId === plaidAccountId || this.isAccountLoading) {
      return;
    }

    this.selectedAccountId = plaidAccountId;
    this.errorMessage = '';
    this.debugFailureStage = '';
    this.debugFailureDetail = '';
    this.isAccountLoading = true;

    this.withStage(
      'transactions-by-account-read',
      this.transactionsService.getTransactionsByAccount(plaidAccountId)
    ).subscribe({
      next: (response) => {
        this.activeTransactions = response.transactions;
        this.applyTransactions(response.transactions, false);
        this.isAccountLoading = false;
      },
      error: (error) => {
        const stageError = this.toStageError('transactions-by-account-read', error);
        this.errorMessage = `Unable to load transactions for this account right now (failed at ${stageError.stage}).`;
        this.debugFailureStage = stageError.stage;
        this.debugFailureDetail = stageError.message;
        this.isAccountLoading = false;
      },
    });
  }

  private syncAndRefetch() {
    return this.withStage('bank-accounts-sync', this.transactionsService.syncBankAccounts()).pipe(
      switchMap(() => this.withStage('transactions-sync', this.transactionsService.syncTransactions())),
      switchMap(() =>
        forkJoin({
          accounts: this.withStage('bank-accounts-read', this.transactionsService.getBankAccounts()),
          transactions: this.withStage('transactions-read', this.transactionsService.getTransactions()),
        })
      ),
      switchMap(({ accounts, transactions }) =>
        of({ accounts: accounts.accounts, transactions: transactions.transactions })
      )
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

  onSearchChange(): void {
    this.rebuildView();
  }

  onSearchInput(event: Event): void {
    const target = event.target as HTMLInputElement | null;
    this.searchQuery = target?.value ?? '';
    this.rebuildView();
  }

  private applyTransactions(
    transactions: TransactionResponseDto[],
    persistAsStoredTransactions: boolean = true
  ): void {
    if (persistAsStoredTransactions) {
      this.storedTransactions = transactions;
    }

    this.transactions = transactions
      .map((transaction) => this.mapTransaction(transaction))
      .filter((transaction) => this.matchesSearch(transaction));
    this.groupedTransactions = this.buildGroupedTransactions();
  }

  private rebuildView(): void {
    if (this.selectedAccountId) {
      this.selectAccountTransactions(this.selectedAccountId);
      return;
    }

    this.applyTransactions(this.activeTransactions, false);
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
    if (this.sortMode !== 'default') {
      const sortedItems = [...this.transactions].sort((a, b) =>
        this.sortMode === 'amount_desc' ? b.amount - a.amount : a.amount - b.amount
      );

      return [
        {
          date: 'Sorted by amount',
          total: sortedItems.reduce(
            (sum, item) => sum + (item.direction === 'credit' ? item.amount : -item.amount),
            0,
          ),
          items: sortedItems,
        },
      ];
    }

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

  private matchesSearch(transaction: TransactionItem): boolean {
    const query = this.normalizeSearch(this.searchQuery);
    if (!query) {
      return true;
    }

    const searchable = this.normalizeSearch([
      transaction.merchant,
      transaction.category,
      transaction.accountName,
      transaction.date,
    ].join(' '));

    return searchable.includes(query);
  }

  private normalizeSearch(value: string): string {
    return value.trim().toLowerCase().replace(/\s+/g, ' ');
  }
}
