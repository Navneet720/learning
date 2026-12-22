package com.bank.exception;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(int accountId) {
        super("Account " + accountId + " was not found.");
    }
}
