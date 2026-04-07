/*  Author: Leon Altamirano
    Date: 4/6/2026
    Description: Repository for the bank_accounts table. Provides lookups by user
    and PlaidItem, and a duplicate check by Plaid account id used during sync.
 */
package com.GroupSix.SingleWallet.repository;

import com.GroupSix.SingleWallet.model.Bank_Accounts;
import com.GroupSix.SingleWallet.model.PlaidItem;
import com.GroupSix.SingleWallet.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BankAccountsRepository extends JpaRepository<Bank_Accounts, Long> {

    List<Bank_Accounts> findByUser(User user);

    List<Bank_Accounts> findByUserAndPlaidItem(User user, PlaidItem plaidItem);

    List<Bank_Accounts> findByPlaidItem(PlaidItem plaidItem);

    Optional<Bank_Accounts> findByPlaidAccountId(String plaidAccountId);

    boolean existsByPlaidAccountId(String plaidAccountId);

    void deleteByPlaidItem(PlaidItem plaidItem);
}
