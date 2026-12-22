package com.bank.exception;

public class DuplicateAccountException extends RuntimeException {
    public DuplicateAccountException(String accountNumber) {
        super("An account with number " + accountNumber + " already exists.");
    }
}
