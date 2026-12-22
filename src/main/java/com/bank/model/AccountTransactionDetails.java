package com.bank.model;

import java.time.LocalDateTime;

/// DTO
public class AccountTransactionDetails {

    private int transactionId;
    private int accountId;
    private String accountHolderName;
    private String transactionType;
    private Double amount;
    private String Description;
    private LocalDateTime createdAt;


    public AccountTransactionDetails(int transactionId, int accountId, String accountHolderName, String transactionType, Double amount, String description, LocalDateTime createdAt) {
        this.transactionId = transactionId;
        this.accountId = accountId;
        this.accountHolderName = accountHolderName;
        this.transactionType = transactionType;
        this.amount = amount;
        Description = description;
        this.createdAt = createdAt;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public int getAccountId() {
        return accountId;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public Double getAmount() {
        return amount;
    }

    public String getDescription() {
        return Description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "AccountTransactionDetails{" +
                "transactionId=" + transactionId +
                ", accountId=" + accountId +
                ", accountHolderName='" + accountHolderName + '\'' +
                ", transactionType='" + transactionType + '\'' +
                ", amount=" + amount +
                ", Description='" + Description + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
