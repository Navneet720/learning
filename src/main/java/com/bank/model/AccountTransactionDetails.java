package com.bank.model;

import java.time.LocalDateTime;

public record AccountTransactionDetails(
        int transactionId,
        int accountId,
        String accountHolderName,
        String transactionType,
        Double amount,
        String description,
        LocalDateTime createdAt
) {
}
