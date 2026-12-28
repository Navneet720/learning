package com.bank.servlet;

import com.bank.dao.AccountDAO;
import com.bank.dao.AccountDAOImpl;
import com.bank.dto.AccountAmountRequest;
import com.bank.dto.AccountTransactionDetails;
import com.bank.dto.TransferRequest;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidAccountException;
import com.bank.exception.InvalidTransactionException;
import com.bank.model.Transaction;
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


@WebServlet("/api/transactions/*")
public class TransactionServlet extends HttpServlet {

    private static final Logger LOGGER =
            Logger.getLogger(TransactionServlet.class.getName());

    private AccountService accountService;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);


    @Override
    public void init() throws ServletException {

        AccountDAO accountDAO = new AccountDAOImpl();

        accountService = new AccountServiceImpl(accountDAO);

        LOGGER.info("TransactionServlet initialized");
    }


    // ==========================================
    // GET
    // ==========================================

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();

        try {

            // GET /api/transactions

            if (pathInfo == null || pathInfo.equals("/")) {

                List<AccountTransactionDetails> transactions =
                        accountService.getAllTransactionDetails();

                writeJson(response, HttpServletResponse.SC_OK, transactions);

            }

            // GET /api/transactions/1

            else if (pathInfo.matches("/\\d+")) {

                int accountId =
                        Integer.parseInt(pathInfo.substring(1));

                List<Transaction> transactions =
                        accountService.getTransactionHistory(accountId);

                writeJson(response, HttpServletResponse.SC_OK, transactions);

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

            if (pathInfo == null) {

                sendError(response,
                        HttpServletResponse.SC_NOT_FOUND,
                        "Endpoint not found");

                return;
            }

            if (!requireJson(request, response)) {
                return;
            }

            boolean successful;
            String operation;

            // POST /api/transactions/deposit
            // POST /api/transactions/withdraw

            if (pathInfo.equals("/deposit") || pathInfo.equals("/withdraw")) {

                AccountAmountRequest dto =
                        readJson(request, AccountAmountRequest.class);

                operation = pathInfo.substring(1);

                if (pathInfo.equals("/deposit")) {

                    successful = accountService.depositMoney(
                            dto.accountId(),
                            dto.amount()
                    );

                } else {

                    successful = accountService.withdrawMoney(
                            dto.accountId(),
                            dto.amount()
                    );
                }

            }

            // POST /api/transactions/transfer

            else if (pathInfo.equals("/transfer")) {

                TransferRequest dto =
                        readJson(request, TransferRequest.class);

                operation = "transfer";

                successful = accountService.transferMoney(
                        dto.fromAccountId(),
                        dto.toAccountId(),
                        dto.amount()
                );

            } else {

                sendError(response,
                        HttpServletResponse.SC_NOT_FOUND,
                        "Endpoint not found");

                return;
            }

            if (successful) {

                sendMessage(response,
                        HttpServletResponse.SC_OK,
                        operation + " successful");

            } else {

                sendError(response,
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        operation + " failed");
            }

        } catch (JsonProcessingException e) {

            sendError(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid JSON request");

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

        } else if (e instanceof InsufficientFundsException) {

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
                    "Transaction API operation failed", e);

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

        LOGGER.info("TransactionServlet destroyed");
    }
}
