package com.bank;

import com.bank.dao.AccountDAO;
import com.bank.dao.AccountDAOImpl;
import com.bank.model.Account;
import com.bank.dto.AccountTransactionDetails;
import com.bank.model.Transaction;
import com.bank.service.AccountService;
import com.bank.service.AccountServiceImpl;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.DuplicateAccountException;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidAccountException;
import com.bank.exception.InvalidTransactionException;
import com.bank.exception.DatabaseOperationException;
import com.bank.exception.AccountDeletionException;
import com.bank.util.DBConnection;

import java.util.List;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;


public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {

        AccountDAO accountDAO = new AccountDAOImpl();
        Scanner sc = new Scanner(System.in);
        AccountService service = new AccountServiceImpl(accountDAO);

        try {
            while (true) {

            System.out.println("===============================");
            System.out.println("=========BANK System =========");
            System.out.println("===============================");

            System.out.println("1. Create Account ");
            System.out.println("2. View  ALl Accounts");
            System.out.println("3. find Account By ID");
            System.out.println("4. Update Account");
            System.out.println("5. Delete Account ");
            System.out.println("6. exit ");
            System.out.println("7. Deposit Money");
            System.out.println("8. Withdraw Money");
            System.out.println("9. Transfer Money");
            System.out.println("10. get history Money");
            System.out.println("11. get Account transaction history ");


            System.out.println("enter your choice");

            try {
                int choice = Integer.parseInt(sc.nextLine());

                switch (choice) {

                    case 1 -> {

                        System.out.println("Enter Customer name");
                        String name = sc.nextLine();

                        System.out.println("Enter AccountNumber name");
                        String accountNumber = sc.nextLine();

                        System.out.println("Enter balance ");
                        double balance = Double.parseDouble(sc.nextLine());

                        Account account = new Account(name, accountNumber, balance);
                        boolean created = service.createAccount(account);

                        if (created) {

                            System.out.println("account create successfully ");
                        } else {
                            System.out.println("account creation failed ");
                        }


                    }
                    case 2 -> {

                        List<Account> accounts = service.getAllAccounts();

                        System.out.println("=========BANK Customer details=========");

                        for (Account a : accounts) {
                            System.out.println("ID: " + a.getId());
                            System.out.println("Name: " + a.getAccountHolder());
                            System.out.println("Account Number: " + a.getAccountNumber());
                            System.out.println("Balance:" + a.getBalance());

                            System.out.println("========= Customer details done=========");

                        }


                    }
                    case 3 -> {

                        System.out.print("Enter account ID: ");

                        int searchId = Integer.parseInt(sc.nextLine());

                        Account found = service.getAccountById(searchId);

                        if (found != null) {

                            System.out.println("Account Found!");

                            System.out.println("ID: " + found.getId());

                            System.out.println("Name: " + found.getAccountHolder());

                            System.out.println("Account Number: " + found.getAccountNumber());

                            System.out.println("Balance: " + found.getBalance());

                        } else {

                            System.out.println("Account not found.");

                        }

                    }
                    case 4 -> {

                        System.out.println("Enter account ID ");
                        int updateId = Integer.parseInt(sc.nextLine());

                        System.out.print("Enter new customer name: ");
                        String newName = sc.nextLine();

                        boolean updated = service.updateAccount(updateId, newName);

                        if (updated) {
                            System.out.println("Account updated successfully");
                        } else {
                            System.out.println("Account update failed");
                        }


                    }
                    case 5 -> {

                        System.out.println("enter account ID");
                        int deleteId = Integer.parseInt(sc.nextLine());

                        boolean deleted = service.deleteAccount(deleteId);

                        if (deleted) {
                            System.out.println("Account deleted successfully!");
                        } else {
                            System.out.println("Account not found or deletion failed!");
                        }



                    }
                    case 6 -> {
                        System.out.println("thanks for using bank");
                        sc.close();

                        return;

                    }
                    case 7 -> {

                        System.out.print("Enter account ID: ");
                        int depositId = Integer.parseInt(sc.nextLine());

                        System.out.print("Enter deposit amount: ");
                        double depositAmount = Double.parseDouble(sc.nextLine());

                        boolean depositResult =
                                service.depositMoney(depositId, depositAmount);

                        if (depositResult) {
                            System.out.println("Money deposited successfully!");
                        } else {
                            System.out.println("Account not found or deposit failed!");
                        }

                    }
                    case 8 -> {

                        System.out.print("Enter account ID: ");
                        int withdrawId = Integer.parseInt(sc.nextLine());

                        System.out.print("Enter withdrawal amount: ");
                        double withdrawAmount = Double.parseDouble(sc.nextLine());

                        boolean withdrawResult =
                                service.withdrawMoney(withdrawId, withdrawAmount);

                        if (withdrawResult) {
                            System.out.println("Money withdrawn successfully!");
                        } else {
                            System.out.println("Insufficient balance or account not found!");
                        }


                    }
                    case 9 -> {
                        System.out.print("Enter account ID From: ");
                        int transferIdFrom = Integer.parseInt(sc.nextLine());

                        System.out.print("Enter account ID To: ");
                        int transferIdTo = Integer.parseInt(sc.nextLine());

                        System.out.print("Enter transfer amount: ");
                        double transferAmount = Double.parseDouble(sc.nextLine());

                        boolean transferResult = service.transferMoney(transferIdFrom, transferIdTo, transferAmount);

                        if (transferResult) {
                            System.out.println("Money transferred successfully!");
                        } else {
                            System.out.println("Transfer failed: check the accounts and available balance.");
                        }


                    }
                    case 10 -> {

                        System.out.print("Enter account ID  ");
                        int getTransactionId = Integer.parseInt(sc.nextLine());

                        List<Transaction> transactionHistory = service.getTransactionHistory(getTransactionId);
                        System.out.println("Transaction details : ");
                        System.out.println("========================");
                        for (Transaction t : transactionHistory) {

                            System.out.println("Transaction Id : " + t.id());
                            System.out.println("Account Id : " + t.accountId());
                            System.out.println("Transaction Type : " + t.transactionType());
                            System.out.println("Amount : " + t.amount());
                            System.out.println("Description : " + t.description());
                            System.out.println("Time created  : " + t.createdAt());

                            System.out.println("========================");

                        }


                    }
                    case 11 -> {


                        List<AccountTransactionDetails> details = service.getAllTransactionDetails();
                        System.out.println("account Transaction details : ");
                        System.out.println("========================");
                        for (AccountTransactionDetails t : details) {

                            System.out.println("Transaction Id : " + t.transactionId());
                            System.out.println("Account Id : " + t.accountId());
                            System.out.println("Transaction Type : " + t.transactionType());
                            System.out.println("Amount : " + t.amount());
                            System.out.println("Description : " + t.description());
                            System.out.println("Time created  : " + t.createdAt());


                            System.out.println("========================");

                        }

                    }
                    default -> {
                        System.out.println("account creation failed ");

                    }
                }
            } catch (AccountNotFoundException | DuplicateAccountException |
                     InsufficientFundsException | InvalidAccountException |
                     InvalidTransactionException | DatabaseOperationException |
                     AccountDeletionException e) {
                System.out.println(e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Invalid number or amount. Please try again.");
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Unexpected banking application error", e);
                System.out.println("Something went wrong. Check the application log.");
            }
            }
        } finally {
            DBConnection.shutdown();
        }

    }

}


//main
//|
//service
//|
//AccountDAO
//
//AccountDAOImpl
//|
//DBConnection
//|
//Postgres

//1: Single Responsibility Principle (SRP)
//2: Open/Closed principle: good approach :use of interface
//3:liskov Substitution principle :this about inheritance
//4 interface Segregation prickle:better approach small interfaced
//5 dependency inversion principle :
