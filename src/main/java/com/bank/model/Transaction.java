package com.bank.model;

import java.time.LocalDateTime;

public class Transaction {

    private int id;
    private int accountID;
    private String transactionType;
    private double amount;
    private String description;
    private LocalDateTime createdAt;

//    Transaction t = new Transaction(1, 10, "deposit", 10.0, "sending", LocalDateTime.now());

    public Transaction(int id, int accountID, String transactionType, double amount, String description, LocalDateTime createdAt) {
        this.id = id;
        this.accountID = accountID;
        this.transactionType = transactionType;
        this.amount = amount;
        this.description = description;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAccountID() {
        return accountID;
    }

    public void setAccountID(int accountID) {
        this.accountID = accountID;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {


        return "Transaction{" +
                "id=" + id +
                ", accountID=" + accountID +
                ", transactionType='" + transactionType + '\'' +
                ", amount=" + amount +
                ", description='" + description + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
