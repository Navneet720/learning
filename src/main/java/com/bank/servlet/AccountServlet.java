
package com.bank.servlet;

import com.bank.dto.CreateAccountRequest;
import com.bank.dto.UpdateAccountRequest;
import com.bank.exception.AccountDeletionException;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.DuplicateAccountException;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidAccountException;
import com.bank.exception.InvalidTransactionException;
import com.bank.model.Account;
import com.bank.dao.AccountDAO;
import com.bank.dao.AccountDAOImpl;
import com.bank.service.AccountService;
import com.bank.service.AccountServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;


@WebServlet("/api/accounts/*")
public class AccountServlet extends HttpServlet {

    private static final Logger LOGGER =
            Logger.getLogger(AccountServlet.class.getName());

    private AccountService accountService;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);


    @Override
    public void init() throws ServletException {

        AccountDAO accountDAO = new AccountDAOImpl();

        accountService = new AccountServiceImpl(accountDAO);

        LOGGER.info("AccountServlet initialized");
    }


    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();

        try {

            // GET /api/accounts
            if (pathInfo == null || pathInfo.equals("/")) {

                List<Account> accounts =
                        accountService.getAllAccounts();

                writeJson(response, HttpServletResponse.SC_OK, accounts);

            }

            // GET /api/accounts/1
            else if (pathInfo.matches("/\\d+")) {

                int accountId =
                        Integer.parseInt(pathInfo.substring(1));

                Account account =
                        accountService.getAccountById(accountId);

                writeJson(response, HttpServletResponse.SC_OK, account);

            } else {

                sendError(response,
                        HttpServletResponse.SC_NOT_FOUND,
                        "Endpoint not found");
            }

        } catch (NumberFormatException e) {

            sendError(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid account ID");

        } catch (RuntimeException e) {

            handleException(response, e);
        }
    }


    // ==========================================
    // POST
    // ==========================================

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();

        try {

            // POST /api/accounts
            // CREATE ACCOUNT

            if (pathInfo == null || pathInfo.equals("/")) {

                if (!requireJson(request, response)) {
                    return;
                }

                CreateAccountRequest dto =
                        readJson(request, CreateAccountRequest.class);

                Account account = new Account(
                        dto.accountHolder(),
                        dto.accountNumber(),
                        dto.balance()
                );

                boolean created =
                        accountService.createAccount(account);

                if (created) {

                    sendMessage(response,
                            HttpServletResponse.SC_CREATED,
                            "Account created successfully");

                } else {

                    sendError(response,
                            HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                            "Could not create account");
                }
            }


            else {

                sendError(response,
                        HttpServletResponse.SC_NOT_FOUND,
                        "Endpoint not found");
            }


        } catch (NumberFormatException e) {

            sendError(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid account ID");

        } catch (JsonProcessingException e) {

            sendError(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid JSON request");

        } catch (RuntimeException e) {

            handleException(response, e);
        }
    }


    // ==========================================
    // PUT
    // ==========================================

    @Override
    protected void doPut(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();

        try {

            // PUT /api/accounts/1

            if (pathInfo == null || !pathInfo.matches("/\\d+")) {

                sendError(response,
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid account URL");

                return;
            }

            if (!requireJson(request, response)) {
                return;
            }

            // Extract account ID

            int accountId =
                    Integer.parseInt(pathInfo.substring(1));

            // Read JSON

            UpdateAccountRequest dto =
                    readJson(request, UpdateAccountRequest.class);

            // Call service

            boolean updated =
                    accountService.updateAccount(
                            accountId,
                            dto.accountHolder()
                    );

            if (updated) {

                sendMessage(response,
                        HttpServletResponse.SC_OK,
                        "Account updated successfully");

            } else {

                sendError(response,
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Could not update account");
            }


        } catch (NumberFormatException e) {

            sendError(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid account ID");

        } catch (JsonProcessingException e) {

            sendError(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid JSON request");

        } catch (RuntimeException e) {

            handleException(response, e);
        }
    }


    // ==========================================
    // DELETE
    // ==========================================

    @Override
    protected void doDelete(HttpServletRequest request,
                            HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();

        try {

            // DELETE /api/accounts/1

            if (pathInfo == null || !pathInfo.matches("/\\d+")) {

                sendError(response,
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid account URL");

                return;
            }

            int accountId =
                    Integer.parseInt(pathInfo.substring(1));

            boolean deleted =
                    accountService.deleteAccount(accountId);

            if (deleted) {

                // 204 means successful deletion, no response body

                response.setStatus(
                        HttpServletResponse.SC_NO_CONTENT
                );

            } else {

                sendError(response,
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Could not delete account");
            }


        } catch (NumberFormatException e) {

            sendError(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid account ID");

        } catch (RuntimeException e) {

            handleException(response, e);
        }
    }


    // ==========================================
    // JSON READING
    // ==========================================

    private <T> T readJson(HttpServletRequest request,
                           Class<T> type) throws IOException {

        return objectMapper.readValue(
                request.getInputStream(),
                type
        );
    }


    // ==========================================
    // CONTENT TYPE VALIDATION
    // ==========================================

    private boolean requireJson(HttpServletRequest request,
                                HttpServletResponse response)
            throws IOException {

        String contentType = request.getContentType();

        if (contentType == null ||
                !contentType.toLowerCase(Locale.ROOT)
                        .startsWith("application/json")) {

            sendError(response,
                    HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE,
                    "Content-Type must be application/json");

            return false;
        }

        return true;
    }


    // ==========================================
    // JSON RESPONSE
    // ==========================================

    private void writeJson(HttpServletResponse response,
                           int status,
                           Object data) throws IOException {

        response.setStatus(status);

        response.setContentType("application/json");

        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(
                response.getWriter(),
                data
        );
    }


    // ==========================================
    // SUCCESS MESSAGE
    // ==========================================

    private void sendMessage(HttpServletResponse response,
                             int status,
                             String message) throws IOException {

        Map<String, String> result = new HashMap<>();

        result.put("message", message);

        writeJson(response, status, result);
    }


    // ==========================================
    // ERROR RESPONSE
    // ==========================================

    private void sendError(HttpServletResponse response,
                           int status,
                           String message) throws IOException {

        Map<String, String> error = new HashMap<>();

        error.put("error", message);

        writeJson(response, status, error);
    }


    // ==========================================
    // CENTRAL EXCEPTION HANDLING
    // ==========================================

    private void handleException(HttpServletResponse response,
                                 RuntimeException e)
            throws IOException {

        if (e instanceof AccountNotFoundException) {

            sendError(response,
                    HttpServletResponse.SC_NOT_FOUND,
                    e.getMessage());

        } else if (e instanceof DuplicateAccountException) {

            sendError(response,
                    HttpServletResponse.SC_CONFLICT,
                    e.getMessage());

        } else if (e instanceof InsufficientFundsException) {

            sendError(response,
                    HttpServletResponse.SC_CONFLICT,
                    e.getMessage());

        } else if (e instanceof AccountDeletionException) {

            sendError(response,
                    HttpServletResponse.SC_CONFLICT,
                    e.getMessage());

        } else if (e instanceof InvalidAccountException ||
                e instanceof InvalidTransactionException) {

            sendError(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage());

        } else {

            LOGGER.log(java.util.logging.Level.SEVERE,
                    "Banking API operation failed", e);

            sendError(response,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "An internal server error occurred");
        }
    }


    // ==========================================
    // SERVLET DESTRUCTION
    // ==========================================

    @Override
    public void destroy() {

        LOGGER.info("AccountServlet destroyed");
    }
}
