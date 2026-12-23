package com.bank.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

//get  database connection from connection pool
public class DBConnection {


    private static final HikariDataSource dataSource;

    private static final HikariConfig config = new HikariConfig();

    static {

        config.setJdbcUrl("jdbc:postgresql://localhost:5432/banking_db");
        config.setUsername("navneetpandey");
        config.setPassword("96993123");

        config.setMaximumPoolSize(10); // The pool can hold up to 10 connections total, idle and in-use.
        config.setMinimumIdle(2);      // HikariCP tries to keep at least 2 idle connections in the pool.
        config.setConnectionTimeout(30000); // Wait up to 30 seconds to borrow a connection, then time out.
        config.setIdleTimeout(600000);  // An idle connection may be removed after 10 minutes,
        // but only when idle connections exceed minimumIdle.
        config.setMaxLifetime(1800000); // A connection is retired after about 30 minutes;
        // HikariCP may retire it slightly earlier.
        dataSource = new HikariDataSource(config);

    }


    public static Connection getConnection() throws SQLException {

        return dataSource.getConnection();
    }

    public static void shutdown() {

        if (dataSource != null) {
            dataSource.close();
        }
    }

}


