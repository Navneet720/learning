package com.bank.model;

import java.time.LocalDateTime;


//java 16 records
public record Transaction(
        int id,
        int accountId,
        String transactionType,
        double amount,
        String description,
        LocalDateTime createdAt
) {
}


