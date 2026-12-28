package com.bank.dto;

public record TransactionRequest(
        int fromAccountId,
        int toAccountId,
        double amount) {
}

