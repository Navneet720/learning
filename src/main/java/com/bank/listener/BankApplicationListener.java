package com.bank.listener;

import com.bank.util.DBConnection;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class BankApplicationListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        DBConnection.initialize();
        System.out.println("==========> app started Hikari Initialized");
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        DBConnection.shutdown();
        System.out.println("==========> app stop Hikari closed");
    }
}
