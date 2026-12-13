package com.bank.dao;


import com.bank.model.Account;
import com.bank.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

//database operations
public class AccountDAO {

    public boolean createAccount(Account account) {

        String sql = "INSERT INTO accounts (account_holder,account_number,balance) VALUES (?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);) {

            ps.setString(1, account.getAccountHolder());
            ps.setString(2, account.getAccountNumber());
            ps.setDouble(3, account.getBalance());

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

    }

}
