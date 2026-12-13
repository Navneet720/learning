package com.bank.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

//create datbase connection
public class DBConnection {

    private static final String URL = "jdbc:postgresql://localhost:5432/banking_db";

    private static final String USERNAME = "navneetpandey";

    private static final String PASSWORD = "96993123";

    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(URL, USERNAME, PASSWORD);

    }

}


