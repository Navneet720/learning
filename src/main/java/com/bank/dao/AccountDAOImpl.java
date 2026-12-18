package com.bank.dao;


import com.bank.model.Account;
import com.bank.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

//database operations
public class AccountDAOImpl implements AccountDAO {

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

    public List<Account> getAllAccounts() {
        List<Account> accounts = new ArrayList<>();

        String sql = "select * from accounts";
        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
        ) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("account_Holder");
                String accountNumber = rs.getString("account_Number");
                double balance = rs.getDouble("balance");

                Account account = new Account(id, name, accountNumber, balance);
                accounts.add(account);
            }


        } catch (SQLException e) {
        }
        return accounts;
    }


    public boolean updateAccount(int id, String name) {

        String sql = "UPDATE accounts SET account_holder = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteAccount(int id) {

        String sql = "DELETE FROM accounts WHERE id = ?";

        try (
                Connection con = DBConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {

            e.printStackTrace();

            return false;
        }
    }


    public Account getAccountById(int id) {

        String sql = "SELECT * FROM accounts WHERE id = ?";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Account(
                            rs.getInt("id"),
                            rs.getString("account_holder"),
                            rs.getString("account_number"),
                            rs.getDouble("balance")
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return null;
    }

    public boolean depositMoney(int id, double amount) {

        String sql = "UPDATE accounts " +
                "SET balance = balance + ? " +
                "WHERE id = ?";

        try (
                Connection con = DBConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setDouble(1, amount);

            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {

            e.printStackTrace();

            return false;
        }
    }

    public boolean withdrawMoney(int id, double amount) {

        String sql = "UPDATE accounts " +
                "SET balance = balance - ? " +
                "WHERE id = ? AND balance >= ?";

        try (
                Connection con = DBConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setDouble(1, amount);

            ps.setInt(2, id);

            ps.setDouble(3, amount);

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {

            e.printStackTrace();

            return false;
        }
    }
}
