package com.bank;

import com.bank.dao.AccountDAO;
import com.bank.model.Account;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        Account account = new Account("jaya baby", "ACC1006", 9000.00);//

        AccountDAO accountDAO = new AccountDAO();

        boolean result = accountDAO.createAccount(account);

        if (result) {
            System.out.println("account create succesfully ");
        } else {
            System.out.println("account creation failed ");
        }

    }
}