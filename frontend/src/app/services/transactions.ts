import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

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

@Injectable({
  providedIn: 'root',
})
export class TransactionsService {
  private readonly transactionsApiUrl = '/api/transactions';
  private readonly bankAccountsApiUrl = '/api/bank-accounts';

  constructor(private readonly http: HttpClient) {}

  getTransactions(): Observable<TransactionsApiResponse> {
    return this.http.get<TransactionsApiResponse>(this.transactionsApiUrl);
  }

  getTransactionsByAccount(plaidAccountId: string): Observable<TransactionsApiResponse> {
    return this.http.get<TransactionsApiResponse>(
      `${this.transactionsApiUrl}/account/${encodeURIComponent(plaidAccountId)}`
    );
  }

  getBankAccounts(): Observable<BankAccountsApiResponse> {
    return this.http.get<BankAccountsApiResponse>(this.bankAccountsApiUrl);
  }

  getPlaidAccounts(): Observable<PlaidAccountsApiResponse> {
    return this.http.get<PlaidAccountsApiResponse>('/api/plaid/accounts');
  }

  createLinkToken(): Observable<CreateLinkTokenResponse> {
    return this.http.post<CreateLinkTokenResponse>('/api/plaid/create-link-token', {});
  }

  exchangePublicToken(payload: ExchangePublicTokenRequest): Observable<ExchangePublicTokenResponse> {
    return this.http.post<ExchangePublicTokenResponse>('/api/plaid/exchange-public-token', payload);
  }

  syncTransactions(): Observable<SyncResponse> {
    return this.http.post<SyncResponse>(`${this.transactionsApiUrl}/sync`, {});
  }

  syncBankAccounts(): Observable<SyncResponse> {
    return this.http.post<SyncResponse>(`${this.bankAccountsApiUrl}/sync`, {});
  }
}
