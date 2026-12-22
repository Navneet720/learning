package com.bank.exception;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(int accountId) {
        super("Account " + accountId + " does not have enough available funds.");
    }
}
