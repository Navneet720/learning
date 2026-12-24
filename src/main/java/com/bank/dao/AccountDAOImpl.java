package com.bank.dao;


import com.bank.model.Account;
import com.bank.model.AccountTransactionDetails;
import com.bank.model.Transaction;
import com.bank.util.DBConnection;
import com.bank.exception.DuplicateAccountException;
import com.bank.exception.DatabaseOperationException;
import com.bank.exception.AccountDeletionException;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//database operations
public class AccountDAOImpl implements AccountDAO {

    public boolean createAccount(Account account) {

        String sql = """
                INSERT INTO accounts (account_holder, account_number, balance)
                VALUES (?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);) {

            ps.setString(1, account.getAccountHolder());
            ps.setString(2, account.getAccountNumber());
            ps.setDouble(3, account.getBalance());

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new DuplicateAccountException(account.getAccountNumber());
            }
            throw new DatabaseOperationException("Could not create account.", e);
        }

    }

    public boolean accountNumberExists(String accountNumber) {
        String sql = """
                SELECT 1
                FROM accounts
                WHERE account_number = ?
                """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Could not check account number.", e);
        }
    }

    public List<Account> getAllAccounts() {
        List<Account> accounts = new ArrayList<>();

        String sql = """
                SELECT *
                FROM accounts
                """;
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
            throw new DatabaseOperationException("Could not load accounts.", e);
        }
        return accounts;
    }


    public boolean updateAccount(int id, String name) {

        String sql = """
                UPDATE accounts
                SET account_holder = ?
                WHERE id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            throw new DatabaseOperationException("Could not update account.", e);
        }
    }

    public boolean deleteAccount(int id) {

        String sql = """
                DELETE FROM accounts
                WHERE id = ?
                """;

        try (
                Connection con = DBConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new AccountDeletionException("Account has linked records and cannot be deleted.", e);
            }
            throw new DatabaseOperationException("Could not delete account.", e);
        }
    }


    public Account getAccountById(int id) {

        String sql = """
                SELECT *
                FROM accounts
                WHERE id = ?
                """;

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
            throw new DatabaseOperationException("Could not find account.", e);
        }

        return null;
    }

    public boolean depositMoney(int id, double amount) {

        String sql = """
                UPDATE accounts
                SET balance = balance + ?
                WHERE id = ?
                """;

        try (
                Connection con = DBConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setDouble(1, amount);

            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            throw new DatabaseOperationException("Could not deposit money.", e);
        }
    }

    public boolean withdrawMoney(int id, double amount) {

        String sql = """
                UPDATE accounts
                SET balance = balance - ?
                WHERE id = ? AND balance >= ?
                """;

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
            throw new DatabaseOperationException("Could not withdraw money.", e);
        }
    }

    public boolean transferMoney(int fromAccountId, int toAccountId, double amount) {

        String lockSql = """
                SELECT id
                FROM accounts
                WHERE id IN (?, ?)
                ORDER BY id
                FOR UPDATE
                """;
        String debitSql = """
                UPDATE accounts
                SET balance = balance - ?
                WHERE id = ? AND balance >= ?
                """;
        String creditSql = """
                UPDATE accounts
                SET balance = balance + ?
                WHERE id = ?
                """;

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int foundAccounts = 0;
                try (PreparedStatement lockPS = con.prepareStatement(lockSql)) {
                    lockPS.setInt(1, fromAccountId);
                    lockPS.setInt(2, toAccountId);
                    try (ResultSet rs = lockPS.executeQuery()) {
                        while (rs.next()) {
                            foundAccounts++;
                        }
                    }
                }
                if (foundAccounts != 2) {
                    con.rollback();
                    return false;
                }

                try (PreparedStatement debitPS = con.prepareStatement(debitSql)) {
                    debitPS.setDouble(1, amount);
                    debitPS.setInt(2, fromAccountId);
                    debitPS.setDouble(3, amount);

                    if (debitPS.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement creditPS = con.prepareStatement(creditSql)) {
                    creditPS.setDouble(1, amount);
                    creditPS.setInt(2, toAccountId);
                    if (creditPS.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                //records Sender history
                insertTransaction(con, fromAccountId, "TRANSFER_OUT", amount, "Transfer to account " + toAccountId);

                //records Receiver  history
                insertTransaction(con, toAccountId, "TRANSFER_IN", amount, "Transfer from account " + fromAccountId);

                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Could not transfer money.", e);
        }

    }


    private void insertTransaction(Connection con, int accountId, String transactionType, double amount, String description) {

        String sql = """
                INSERT INTO transactions (account_id, transaction_type, amount, description)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accountId);
            ps.setString(2, transactionType);
            ps.setDouble(3, amount);
            ps.setString(4, description);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseOperationException("Could not record transaction.", e);
        }
    }

    public List<Transaction> getTransactionHistory(int accountId) {
        List<Transaction> transactions = new ArrayList<>();

        String sql = """
                SELECT id, account_id, transaction_type, amount, description, created_at
                FROM transactions
                WHERE account_id = ?
                ORDER BY created_at DESC, id DESC
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);) {

            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Timestamp timestamp = rs.getTimestamp("created_at");

                    Transaction transaction = new Transaction(rs.getInt("id"),
                            rs.getInt("account_id"),
                            rs.getString("transaction_type"),
                            rs.getDouble("amount"),
                            rs.getString("description"),
                            timestamp.toLocalDateTime());

                    transactions.add(transaction);

                }

            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Could not load transaction history.", e);
        }
        return transactions;
    }


    public List<AccountTransactionDetails> getAllTransactionDetails() {

        List<AccountTransactionDetails> transactionDetails = new ArrayList<>();


        String sql = """
                select t.id as transaction_id,
                       a.id as account_id,
                       a.account_holder,
                       t.transaction_type,
                       t.amount,
                       t.description,
                       t.created_at
                from accounts a
                inner join transactions t on a.id = t.account_id
                order by t.created_at desc, t.id desc;
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
        ) {
            while (rs.next()) {

                Timestamp timestamp = rs.getTimestamp("created_at");

                AccountTransactionDetails accountTransactionDetails = new AccountTransactionDetails(
                        rs.getInt("transaction_id"),
                        rs.getInt("account_id"), rs.getString("account_holder"),
                        rs.getString("transaction_type"), rs.getDouble("amount"),
                        rs.getString("description"), timestamp.toLocalDateTime()
                );

                transactionDetails.add(accountTransactionDetails);
            }


        } catch (SQLException e) {
            throw new DatabaseOperationException("Could not load accounts.", e);
        }
        return transactionDetails;
    }

}
