package com.bank;

import com.bank.dao.AccountDAO;
import com.bank.model.Account;
import com.bank.util.DBConnection;

import java.util.List;
import java.util.Scanner;


public class Main {
    public static void main(String[] args) {

//        Account account = new Account("jaya baby", "ACC1006", 9000.00);//

        Scanner sc = new Scanner(System.in);
        AccountDAO accountDAO = new AccountDAO();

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

            System.out.println("enter your choice");

            try {
                int choice = Integer.parseInt(sc.nextLine());

                switch (choice) {

                    case 1:

                        System.out.println("Enter Customer name");
                        String name = sc.nextLine();

                        System.out.println("Enter AccountNumber name");
                        String accountNumber = sc.nextLine();

                        System.out.println("Enter balance ");
                        double balance = Double.parseDouble(sc.nextLine());

                        Account account = new Account(name, accountNumber, balance);
                        boolean created = accountDAO.createAccount(account);

                        if (created) {

                            System.out.println("account create succesfully ");
                        } else {
                            System.out.println("account creation failed ");
                        }

                        break;

                    case 2:

                        List<Account> accounts = accountDAO.getAllAccounts();

                        System.out.println("=========BANK Customer details=========");

                        for (Account a : accounts) {
                            System.out.println("ID: " + a.getId());
                            System.out.println("Name: " + a.getAccountHolder());
                            System.out.println("Account Number: " + a.getAccountNumber());
                            System.out.println("Balance:" + a.getBalance());

                            System.out.println("========= Customer details done=========");

                        }

                        break;

                    case 3:

                        System.out.print("Enter account ID: ");

                        int searchId = Integer.parseInt(sc.nextLine());

                        Account found = accountDAO.getAccountById(searchId);

                        if (found != null) {

                            System.out.println("Account Found!");

                            System.out.println("ID: " + found.getId());

                            System.out.println("Name: " + found.getAccountHolder());

                            System.out.println("Account Number: " + found.getAccountNumber());

                            System.out.println("Balance: " + found.getBalance());

                        } else {

                            System.out.println("Account not found.");

                        }
                        break;

                    case 4:

                        System.out.println("Enter account ID ");
                        int updateId = Integer.parseInt(sc.nextLine());

                        System.out.print("Enter new customer name: ");
                        String newName = sc.nextLine();

                        boolean updated = accountDAO.updateAccount(updateId, newName);

                        if (updated) {
                            System.out.println("Account updated successfully");
                        } else {
                            System.out.println("Account update failed");
                        }

                        break;

                    case 5:

                        System.out.println("enter account ID");
                        int deleteId = Integer.parseInt(sc.nextLine());

                        boolean deleted = accountDAO.deleteAccount(deleteId);

                        if (deleted) {
                            System.out.println("Account deleted successfully!");
                        } else {
                            System.out.println("Account not found or deletion failed!");
                        }

                        break;


                    case 6:
                        System.out.println("thanks for using bank");
                        sc.close();

                        return;


                    default:
                        System.out.println("account creation failed ");


                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number or amount. Please try again.");
            } catch (Exception e) {
                System.out.println("something went wrong" + e.getMessage());
            }
        }


//        AccountDAO accountDAO = new AccountDAO();


//        boolean result = accountDAO.createAccount(account);

//        if (result) {
//            System.out.println("account create succesfully ");
//        } else {
//            System.out.println("account creation failed ");
//        }

//getall
//        AccountDAO accountDAO = new AccountDAO();


//        update
//        AccountDAO accountDAO = new AccountDAO();
//
//        boolean result = accountDAO.updateAccount(account);
//
//        if (result) {
//            System.out.println("Account updated successfully");
//        } else {
//            System.out.println("Account update failed");
//        }


//delete
//        AccountDAO dao = new AccountDAO();
//
//        int accountId = 2;
//
//        boolean result = dao.deleteAccount(accountId);
//
//        if (result) {
//
//            System.out.println("Account deleted successfully!");
//
//        } else {
//
//            System.out.println("Account not found or deletion failed!");
//
//        }

    }

}


//main
//|
//service
//|
//AccountDAO
//|
//DBConnection
//|
//Postgres