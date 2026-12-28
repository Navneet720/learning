package com.bank.listener;

import com.bank.util.DBConnection;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.logging.Logger;

@WebListener
public class BankApplicationListener implements ServletContextListener {

    private static final Logger LOGGER =
            Logger.getLogger(BankApplicationListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent event) {
        DBConnection.initialize();
        LOGGER.info("Application started; HikariCP initialized");
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        DBConnection.shutdown();
        LOGGER.info("Application stopped; HikariCP shut down");
    }
}
