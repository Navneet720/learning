package com.bank.dao;

import com.bank.model.Account;
import com.bank.model.AccountTransactionDetails;
import com.bank.model.Transaction;

import java.util.List;


public interface AccountDAO {

    public boolean createAccount(Account account);

    boolean accountNumberExists(String accountNumber);

    public List<Account> getAllAccounts();

    public boolean updateAccount(int id, String name);

    public boolean deleteAccount(int id);

    public Account getAccountById(int id);

    public boolean depositMoney(int id, double amount);

    public boolean withdrawMoney(int id, double amount);

    public boolean transferMoney(int fromAccountId, int toAccountId, double amount);

    List<Transaction> getTransactionHistory(int accountId);

    List<AccountTransactionDetails> getAllTransactionDetails();
}
