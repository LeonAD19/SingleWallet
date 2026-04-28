import { inject } from '@angular/core';
import { ResolveFn } from '@angular/router';
import { of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import {
  TransactionsService,
  WalletData,
} from '../services/transactions';

const EMPTY_WALLET_DATA: WalletData = {
  accounts: { accounts: [], totalAccounts: 0 },
  transactions: { transactions: [], totalTransactions: 0 },
  plaidAccounts: { accounts: [], totalAccounts: 0, totalBalance: 0 },
};

export const walletDataResolver: ResolveFn<WalletData> = () => {
  const transactionsService = inject(TransactionsService);

  return transactionsService.getWalletData().pipe(catchError(() => of(EMPTY_WALLET_DATA)));
};
