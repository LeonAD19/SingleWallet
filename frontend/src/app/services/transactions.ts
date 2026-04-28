import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, forkJoin, of } from 'rxjs';
import { finalize, map, shareReplay, switchMap, tap } from 'rxjs/operators';

export interface TransactionResponseDto {
  id: number;
  plaidTransactionId: string;
  amount: number;
  description: string;
  category: string | null;
  transactionDate: string;
  type: 'credit' | 'debit' | string;
  accountName: string | null;
  institutionName: string | null;
  createdAt: string;
}

export interface TransactionsApiResponse {
  transactions: TransactionResponseDto[];
  totalTransactions: number;
  plaidAccountId?: string;
}

export interface BankAccountResponseDto {
  id: number;
  plaidAccountId: string;
  accountName: string;
  mask: string;
  balance: number;
  currency: string;
  institutionName: string | null;
  createdAt: string;
}

export interface BankAccountsApiResponse {
  accounts: BankAccountResponseDto[];
  totalAccounts: number;
}

export interface PlaidAccountDto {
  accountId: string;
  name: string;
  officialName: string | null;
  type: string;
  subtype: string | null;
  currentBalance: number | null;
  availableBalance: number | null;
  institutionName: string | null;
  itemId: string;
}

export interface PlaidAccountsApiResponse {
  accounts: PlaidAccountDto[];
  totalAccounts: number;
  totalBalance: number;
}

export interface SyncResponse {
  syncedTransactions?: number;
  syncedAccounts?: number;
  message: string;
}

export interface CreateLinkTokenResponse {
  linkToken: string;
  message: string;
}

export interface ExchangePublicTokenRequest {
  publicToken: string;
  institutionId: string;
  institutionName: string;
}

export interface ExchangePublicTokenResponse {
  itemId: string;
  institutionName: string;
  message: string;
}

export interface TransferRequest {
  fromPlaidAccountId: string;
  toPlaidAccountId: string;
  amount: number;
  note?: string;
}

export interface TransferResponse {
  message: string;
  transfer: {
    message: string;
    fromPlaidAccountId: string;
    toPlaidAccountId: string;
    amount: number;
    fromBalance: number;
    toBalance: number;
  };
}

export interface RecurringTransferRequest {
  fromPlaidAccountId: string;
  toPlaidAccountId: string;
  amount: number;
  frequency: 'weekly' | 'biweekly' | 'monthly';
  startDate: string;
  note?: string;
}

export interface RecurringTransferRecord {
  id: number;
  fromPlaidAccountId: string;
  toPlaidAccountId: string;
  amount: number;
  frequency: 'weekly' | 'biweekly' | 'monthly' | string;
  startDate: string;
  note: string | null;
  status: string;
  createdAt: string;
}

export interface RecurringTransfersResponse {
  recurringTransfers: RecurringTransferRecord[];
  totalRecurringTransfers: number;
}

export interface CreateRecurringTransferResponse {
  message: string;
  recurringTransfer: RecurringTransferRecord;
}

export interface PlaidSyncResult {
  bankAccounts: SyncResponse;
  transactions: SyncResponse;
}

export interface WalletData {
  accounts: BankAccountsApiResponse;
  transactions: TransactionsApiResponse;
  plaidAccounts: PlaidAccountsApiResponse;
}

@Injectable({
  providedIn: 'root',
})
export class TransactionsService {
  private readonly transactionsApiUrl = '/api/transactions';
  private readonly bankAccountsApiUrl = '/api/bank-accounts';
  private readonly recurringTransfersApiUrl = '/api/recurring-transfers';
  private syncInFlight$: Observable<PlaidSyncResult> | null = null;
  private bankAccountsCache: BankAccountsApiResponse | null = null;
  private transactionsCache: TransactionsApiResponse | null = null;
  private plaidAccountsCache: PlaidAccountsApiResponse | null = null;
  private recurringTransfersCache: RecurringTransfersResponse | null = null;
  private bankAccountsInFlight$: Observable<BankAccountsApiResponse> | null = null;
  private transactionsInFlight$: Observable<TransactionsApiResponse> | null = null;
  private plaidAccountsInFlight$: Observable<PlaidAccountsApiResponse> | null = null;
  private recurringTransfersInFlight$: Observable<RecurringTransfersResponse> | null = null;

  constructor(private readonly http: HttpClient) {}

  getTransactions(forceRefresh: boolean = false): Observable<TransactionsApiResponse> {
    if (!forceRefresh && this.transactionsCache) {
      return of(this.transactionsCache);
    }

    if (!forceRefresh && this.transactionsInFlight$) {
      return this.transactionsInFlight$;
    }

    this.transactionsInFlight$ = this.http.get<TransactionsApiResponse>(this.transactionsApiUrl).pipe(
      tap((response) => {
        this.transactionsCache = response;
      }),
      finalize(() => {
        this.transactionsInFlight$ = null;
      }),
      shareReplay(1)
    );

    return this.transactionsInFlight$;
  }

  getTransactionsByAccount(plaidAccountId: string): Observable<TransactionsApiResponse> {
    return this.http.get<TransactionsApiResponse>(
      `${this.transactionsApiUrl}/account/${encodeURIComponent(plaidAccountId)}`
    );
  }

  getBankAccounts(forceRefresh: boolean = false): Observable<BankAccountsApiResponse> {
    if (!forceRefresh && this.bankAccountsCache) {
      return of(this.bankAccountsCache);
    }

    if (!forceRefresh && this.bankAccountsInFlight$) {
      return this.bankAccountsInFlight$;
    }

    this.bankAccountsInFlight$ = this.http.get<BankAccountsApiResponse>(this.bankAccountsApiUrl).pipe(
      tap((response) => {
        this.bankAccountsCache = response;
      }),
      finalize(() => {
        this.bankAccountsInFlight$ = null;
      }),
      shareReplay(1)
    );

    return this.bankAccountsInFlight$;
  }

  getPlaidAccounts(forceRefresh: boolean = false): Observable<PlaidAccountsApiResponse> {
    if (!forceRefresh && this.plaidAccountsCache) {
      return of(this.plaidAccountsCache);
    }

    if (!forceRefresh && this.plaidAccountsInFlight$) {
      return this.plaidAccountsInFlight$;
    }

    this.plaidAccountsInFlight$ = this.http.get<PlaidAccountsApiResponse>('/api/plaid/accounts').pipe(
      tap((response) => {
        this.plaidAccountsCache = response;
      }),
      finalize(() => {
        this.plaidAccountsInFlight$ = null;
      }),
      shareReplay(1)
    );

    return this.plaidAccountsInFlight$;
  }

  createLinkToken(): Observable<CreateLinkTokenResponse> {
    return this.http.post<CreateLinkTokenResponse>('/api/plaid/create-link-token', {});
  }

  exchangePublicToken(payload: ExchangePublicTokenRequest): Observable<ExchangePublicTokenResponse> {
    return this.http.post<ExchangePublicTokenResponse>('/api/plaid/exchange-public-token', payload).pipe(
      tap(() => this.invalidateWalletCache())
    );
  }

  syncTransactions(): Observable<SyncResponse> {
    return this.http.post<SyncResponse>(`${this.transactionsApiUrl}/sync`, {}).pipe(
      tap(() => {
        this.transactionsCache = null;
      })
    );
  }

  syncBankAccounts(): Observable<SyncResponse> {
    return this.http.post<SyncResponse>(`${this.bankAccountsApiUrl}/sync`, {}).pipe(
      tap(() => {
        this.bankAccountsCache = null;
        this.plaidAccountsCache = null;
      })
    );
  }

  syncPlaidData(): Observable<PlaidSyncResult> {
    if (!this.syncInFlight$) {
      this.syncInFlight$ = this.syncBankAccounts().pipe(
        switchMap((bankAccounts) =>
          this.syncTransactions().pipe(
            map((transactions) => ({ bankAccounts, transactions }))
          )
        ),
        tap(() => this.invalidateWalletCache()),
        finalize(() => {
          this.syncInFlight$ = null;
        }),
        shareReplay(1)
      );
    }

    return this.syncInFlight$;
  }

  getWalletData(forceRefresh: boolean = false): Observable<WalletData> {
    return forkJoin({
      accounts: this.getBankAccounts(forceRefresh),
      transactions: this.getTransactions(forceRefresh),
      plaidAccounts: this.getPlaidAccounts(forceRefresh),
    });
  }

  transferBetweenAccounts(payload: TransferRequest): Observable<TransferResponse> {
    return this.http.post<TransferResponse>(`${this.transactionsApiUrl}/transfer`, payload).pipe(
      tap(() => this.invalidateWalletCache())
    );
  }

  createRecurringTransfer(payload: RecurringTransferRequest): Observable<CreateRecurringTransferResponse> {
    return this.http.post<CreateRecurringTransferResponse>(this.recurringTransfersApiUrl, payload).pipe(
      tap(() => {
        this.recurringTransfersCache = null;
        this.recurringTransfersInFlight$ = null;
      })
    );
  }

  getRecurringTransfers(forceRefresh: boolean = false): Observable<RecurringTransfersResponse> {
    if (!forceRefresh && this.recurringTransfersCache) {
      return of(this.recurringTransfersCache);
    }

    if (!forceRefresh && this.recurringTransfersInFlight$) {
      return this.recurringTransfersInFlight$;
    }

    this.recurringTransfersInFlight$ = this.http
      .get<RecurringTransfersResponse>(this.recurringTransfersApiUrl)
      .pipe(
        tap((response) => {
          this.recurringTransfersCache = response;
        }),
        finalize(() => {
          this.recurringTransfersInFlight$ = null;
        }),
        shareReplay(1)
      );

    return this.recurringTransfersInFlight$;
  }

  invalidateWalletCache(): void {
    this.bankAccountsCache = null;
    this.transactionsCache = null;
    this.plaidAccountsCache = null;
    this.recurringTransfersCache = null;
    this.bankAccountsInFlight$ = null;
    this.transactionsInFlight$ = null;
    this.plaidAccountsInFlight$ = null;
    this.recurringTransfersInFlight$ = null;
  }
}
