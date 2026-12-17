package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.model.Account;

import java.util.List;

public class AccountService {

    private final AccountDAO accountDAO;

    public AccountService(AccountDAO accountDA) {
        this.accountDAO = new AccountDAO();
    }


    public boolean createAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException(
                    "Account canot be null"
            );
        }
        if (account.getAccountHolder() == null || account.getAccountHolder().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Name canot be null"
            );
        }
        if (account.getAccountNumber() == null) {
            throw new IllegalArgumentException(
                    "Account Number canot be null"
            );
        }
        if (account.getBalance() < 0 || account.getBalance() == 0) {
            throw new IllegalArgumentException(
                    "balance canot be less than 0 or negative "
            );
        }

        return accountDAO.createAccount(account);
    }

    public List<Account> getAllAccounts() {
        return accountDAO.getAllAccounts();
    }

    public boolean updateAccount(int id, String name) {
        return accountDAO.updateAccount(id, name);
    }

    public Account getAccountById(int id) {
        return accountDAO.getAccountById(id);
    }

    public boolean deleteAccount(int id) {
        return accountDAO.deleteAccount(id);
    }

}