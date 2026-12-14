package com.bank.model;

//holds account data
public class Account {

    private int id;

    private String accountHolder;//Tvishu

    private String accountNumber;//ACC1005

    private double balance;//5000


    public Account(String accountHolder, String accountNumber, Double balance) {

        this.accountHolder = accountHolder;
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    //get
    public Account(int id, String accountHolder, String accountNumber, Double balance) {

        this.accountHolder = accountHolder;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.id = id;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public int getId() {
        return id;
    }
}
