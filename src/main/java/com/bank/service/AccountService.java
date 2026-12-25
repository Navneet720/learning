package com.bank.service;

import com.bank.model.Account;
import com.bank.model.AccountTransactionDetails;
import com.bank.model.Transaction;

import java.util.List;

/**
 * Business operations available to application entry points.
 */
public interface AccountService {
    boolean createAccount(Account account);

    List<Account> getAllAccounts();

    Account getAccountById(int id);

    boolean updateAccount(int id, String name);

    boolean deleteAccount(int id);

    boolean depositMoney(int id, double amount);

    boolean withdrawMoney(int id, double amount);

    boolean transferMoney(int fromAccountId, int toAccountId, double amount);

    List<Transaction> getTransactionHistory(int accountId);

    List<AccountTransactionDetails> getAllTransactionDetails();
}
