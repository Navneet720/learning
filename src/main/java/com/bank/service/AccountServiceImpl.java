package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.DuplicateAccountException;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidAccountException;
import com.bank.exception.InvalidTransactionException;
import com.bank.model.Account;
import com.bank.model.AccountTransactionDetails;
import com.bank.model.Transaction;

import java.util.List;
import java.util.Objects;


public class AccountServiceImpl implements AccountService {
    private final AccountDAO accountDAO;

    public AccountServiceImpl(AccountDAO accountDAO) {
        this.accountDAO = Objects.requireNonNull(accountDAO, "accountDAO");
    }

    @Override
    public boolean createAccount(Account account) {

        if (account == null) {
            throw new InvalidAccountException("Account cannot be null");
        }
        if (account.getAccountHolder() == null || account.getAccountHolder().isBlank()) {
            throw new InvalidAccountException("Account holder name cannot be blank");
        }
        if (account.getAccountNumber() == null || account.getAccountNumber().isBlank()) {
            throw new InvalidAccountException("Account number cannot be blank");
        }
        if (!Double.isFinite(account.getBalance()) || account.getBalance() < 0) {
            throw new InvalidAccountException("Balance must be a finite, non-negative amount");
        }
        if (accountDAO.accountNumberExists(account.getAccountNumber())) {
            throw new DuplicateAccountException(account.getAccountNumber());
        }

        return accountDAO.createAccount(account);
    }

    @Override
    public List<Account> getAllAccounts() {
        return accountDAO.getAllAccounts();
    }

    @Override
    public boolean updateAccount(int id, String name) {
        validateId(id);
        if (name == null || name.isBlank()) {
            throw new InvalidAccountException("Account holder name cannot be blank");
        }
        getAccountById(id);
        return accountDAO.updateAccount(id, name);
    }

    @Override
    public Account getAccountById(int id) {
        validateId(id);
        Account account = accountDAO.getAccountById(id);
        if (account == null) throw new AccountNotFoundException(id);
        return account;
    }

    @Override
    public boolean deleteAccount(int id) {
        validateId(id);
        getAccountById(id);
        return accountDAO.deleteAccount(id);
    }

    @Override
    public boolean depositMoney(int id, double amount) {
        validateId(id);
        validateTransactionAmount(amount);
        getAccountById(id);
        return accountDAO.depositMoney(id, amount);
    }

    @Override
    public boolean withdrawMoney(int id, double amount) {
        validateId(id);
        validateTransactionAmount(amount);
        Account account = getAccountById(id);
        if (account.getBalance() < amount) throw new InsufficientFundsException(id);
        return accountDAO.withdrawMoney(id, amount);
    }

    @Override
    public boolean transferMoney(int fromAccountId, int toAccountId, double amount) {
        validateId(fromAccountId);
        validateId(toAccountId);
        if (fromAccountId == toAccountId) {
            throw new InvalidTransactionException("Source and destination accounts must be different");
        }
        validateTransactionAmount(amount);
        Account source = getAccountById(fromAccountId);
        getAccountById(toAccountId);
        if (source.getBalance() < amount) throw new InsufficientFundsException(fromAccountId);
        return accountDAO.transferMoney(fromAccountId, toAccountId, amount);
    }

    @Override
    public List<Transaction> getTransactionHistory(int accountId) {
        validateId(accountId);
        return accountDAO.getTransactionHistory(accountId);
    }

    @Override
    public List<AccountTransactionDetails> getAllTransactionDetails() {
        return accountDAO.getAllTransactionDetails();
    }

    private void validateId(int id) {
        if (id <= 0) throw new InvalidTransactionException("Account ID must be positive");
    }

    private void validateTransactionAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new InvalidTransactionException("Transaction amount must be a finite, positive amount");
        }
    }
}
