package com.bank.servlet;


import com.bank.dao.AccountDAO;
import com.bank.dao.AccountDAOImpl;
import com.bank.dto.CreateAccountRequest;
import com.bank.model.Account;
import com.bank.service.AccountService;
import com.bank.service.AccountServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

@WebServlet("/api/accounts/*")
public class AccountServlet extends HttpServlet {

    private AccountService service;

    private final ObjectMapper objectMapper = new ObjectMapper();


    @Override
    public void init() throws ServletException {
        AccountDAO accountDAO = new AccountDAOImpl();
        service = new AccountServiceImpl(accountDAO);
    }

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {


        String pathInfo = request.getPathInfo();

        try {

            if (pathInfo == null || pathInfo.equals("/")) {

                List<Account> accounts = service.getAllAccounts();

                response.setStatus(HttpServletResponse.SC_OK);
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");

                objectMapper.writeValue(response.getWriter(), accounts);

            } else {

                int accountId = Integer.parseInt(pathInfo.substring(1));
                Account account = service.getAccountById(accountId);

                response.setStatus(HttpServletResponse.SC_OK);
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");

                objectMapper.writeValue(response.getWriter(), account);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        try {

            CreateAccountRequest requestDTO = objectMapper.readValue(
                    request.getInputStream(), CreateAccountRequest.class);

            Account account = new Account(
                    requestDTO.accountHolder(), requestDTO.accountNumber(), requestDTO.balance()
            );
            boolean created = service.createAccount(account);

            if (created) {

                response.setStatus(HttpServletResponse.SC_CREATED);
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");

            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
            }

            objectMapper.writeValue(response.getWriter(), "Message: Account create successfully ");

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
