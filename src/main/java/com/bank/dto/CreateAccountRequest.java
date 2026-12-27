package com.bank.dto;

public record CreateAccountRequest(
        String accountHolder,
        String accountNumber,
        double balance
) {
}
