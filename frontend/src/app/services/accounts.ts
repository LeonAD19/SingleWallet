import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, timeout } from 'rxjs';

export interface StoredBankAccount {
  id: number;
  plaidAccountId: string;
  accountName: string;
  mask: string;
  balance: number;
  currency: string;
  institutionName: string;
  createdAt: string;
}

export interface StoredBankAccountsResponse {
  accounts: StoredBankAccount[];
  totalAccounts: number;
}

export interface StoredTransaction {
  id: number;
  plaidTransactionId: string;
  amount: number;
  description: string;
  category: string;
  transactionDate: string;
  type: 'credit' | 'debit';
  accountName: string;
  institutionName: string;
  createdAt: string;
}

export interface StoredTransactionsResponse {
  transactions: StoredTransaction[];
  totalTransactions: number;
}

export interface LinkedInstitution {
  itemId: string;
  institutionId: string;
  institutionName: string;
  isActive: boolean;
}

export interface LinkedInstitutionsResponse {
  institutions: LinkedInstitution[];
  totalInstitutions: number;
}

export interface SyncResponse {
  message: string;
  syncedAccounts?: number;
  syncedTransactions?: number;
}

@Injectable({
  providedIn: 'root',
})
export class Accounts {
  private readonly rootApiUrl = '/api';
  private readonly plaidScopedApiUrl = '/api/api';
  private readonly requestTimeoutMs = 10000;

  constructor(private http: HttpClient) {}

  getStoredBankAccounts(): Observable<StoredBankAccountsResponse> {
    return this.http.get<StoredBankAccountsResponse>(`${this.plaidScopedApiUrl}/bank-accounts`).pipe(
      timeout(this.requestTimeoutMs),
    );
  }

  syncBankAccounts(): Observable<SyncResponse> {
    return this.http.post<SyncResponse>(`${this.plaidScopedApiUrl}/bank-accounts/sync`, {}).pipe(
      timeout(this.requestTimeoutMs),
    );
  }

  getStoredTransactions(): Observable<StoredTransactionsResponse> {
    return this.http.get<StoredTransactionsResponse>(`${this.plaidScopedApiUrl}/transactions`).pipe(
      timeout(this.requestTimeoutMs),
    );
  }

  syncTransactions(): Observable<SyncResponse> {
    return this.http.post<SyncResponse>(`${this.plaidScopedApiUrl}/transactions/sync`, {}).pipe(
      timeout(this.requestTimeoutMs),
    );
  }

  getLinkedInstitutions(): Observable<LinkedInstitutionsResponse> {
    return this.http.get<LinkedInstitutionsResponse>(`${this.plaidScopedApiUrl}/plaid/institutions`).pipe(
      timeout(this.requestTimeoutMs),
    );
  }

  createLinkToken(): Observable<{ linkToken: string; message: string }> {
    return this.http.post<{ linkToken: string; message: string }>(`${this.plaidScopedApiUrl}/plaid/create-link-token`, {}).pipe(
      timeout(this.requestTimeoutMs),
    );
  }

  exchangePublicToken(payload: {
    publicToken: string;
    institutionId: string;
    institutionName: string;
  }): Observable<{ itemId: string; institutionName: string; message: string }> {
    return this.http.post<{ itemId: string; institutionName: string; message: string }>(`${this.plaidScopedApiUrl}/plaid/exchange-public-token`, payload).pipe(
      timeout(this.requestTimeoutMs),
    );
  }

  getPlaidHealth(): Observable<{ status: string; environment: string; message: string }> {
    return this.http.get<{ status: string; environment: string; message: string }>(`${this.rootApiUrl}/plaid/health`).pipe(
      timeout(this.requestTimeoutMs),
    );
  }
}
