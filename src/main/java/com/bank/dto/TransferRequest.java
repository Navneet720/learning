package com.bank.dto;

public record TransferRequest(
        int fromAccountId,
        int toAccountId,
        double amount
) {
}