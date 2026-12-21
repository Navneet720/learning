package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.model.Account;
import com.bank.model.Transaction;

import java.util.List;

public class AccountService {

    private final AccountDAO accountDAO;

    public AccountService(AccountDAO accountDA) {
        this.accountDAO = accountDA;
        AccountDAO accountDAO;
    }


    public boolean createAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException(
                    "Account cannot be null"
            );
        }
        if (account.getAccountHolder() == null || account.getAccountHolder().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Account holder name cannot be blank"
            );
        }
        if (account.getAccountNumber() == null || account.getAccountNumber().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Account number cannot be blank"
            );
        }
        if (!Double.isFinite(account.getBalance()) || account.getBalance() < 0) {
            throw new IllegalArgumentException(
                    "Balance must be a finite, non-negative amount"
            );
        }

        return accountDAO.createAccount(account);
    }

    public List<Account> getAllAccounts() {
        return accountDAO.getAllAccounts();
    }

    public boolean updateAccount(int id, String name) {
        validateId(id);
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Account holder name cannot be blank");
        }
        return accountDAO.updateAccount(id, name);
    }

    public Account getAccountById(int id) {
        validateId(id);
        return accountDAO.getAccountById(id);
    }

    public boolean deleteAccount(int id) {
        validateId(id);
        return accountDAO.deleteAccount(id);
    }

    public boolean depositMoney(int id, double amount) {
        validateId(id);
        validateTransactionAmount(amount);
        return accountDAO.depositMoney(id, amount);
    }


    public boolean withdrawMoney(int id, double amount) {
        validateId(id);
        validateTransactionAmount(amount);
        return accountDAO.withdrawMoney(id, amount);
    }


    public boolean transferMoney(int fromAccountId, int toAccountId, double amount) {
        validateId(fromAccountId);
        validateId(toAccountId);
        if (fromAccountId == toAccountId) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }
        validateTransactionAmount(amount);
        return accountDAO.transferMoney(fromAccountId, toAccountId, amount);
    }

    public List<Transaction> getTransactionHistory(int accountId) {
        validateId(accountId);
        return accountDAO.getTransactionHistory(accountId);
    }


    private void validateId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Account ID must be positive");
        }
    }

    private void validateTransactionAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Transaction amount must be a finite, positive amount");
        }
    }


}
