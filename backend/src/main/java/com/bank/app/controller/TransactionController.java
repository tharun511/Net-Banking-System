package com.bank.app.controller;

import com.bank.app.dto.ApiResponse;
import com.bank.app.dto.DepositRequest;
import com.bank.app.dto.TransferRequest;
import com.bank.app.entity.Transaction;
import com.bank.app.service.AccountService;
import com.bank.app.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller for transaction-related operations.
 *
 * <p>Handles fund transfers, deposits, and statement retrieval.
 */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final AccountService accountService;

    /**
     * Constructs a new TransactionController with required dependencies.
     *
     * @param transactionService the transaction service for data operations
     * @param accountService the account service for ownership verification
     */
    public TransactionController(TransactionService transactionService, AccountService accountService) {
        this.transactionService = transactionService;
        this.accountService = accountService;
    }

    /**
     * Transfers funds from one account to another.
     *
     * <p>Validates the transaction PIN and source account ownership before processing.
     *
     * @param req the transfer request containing account details and amount
     * @param auth the authenticated user's security context
     * @return response containing the completed transaction
     */
    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<Transaction>> transfer(@Valid @RequestBody TransferRequest req, Authentication auth) {
        if (req.getMpin() == null || !req.getMpin().matches("\\d{4,6}")) {
            return ResponseEntity.badRequest().body(ApiResponse.fail("Invalid transaction PIN"));
        }

        Transaction txn = transactionService.transfer(auth.getName(), req);
        return ResponseEntity.ok(ApiResponse.ok("Transfer completed successfully", txn));
    }

    /**
     * Adds funds to a user's account from an external source.
     *
     * <p>Simulates deposits via UPI, debit card, or other net-banking channels.
     *
     * @param req the deposit request containing account number and amount
     * @param auth the authenticated user's security context
     * @return response containing the completed transaction
     */
    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<Transaction>> deposit(@Valid @RequestBody DepositRequest req, Authentication auth) {
        Transaction txn = transactionService.deposit(auth.getName(), req);
        return ResponseEntity.ok(ApiResponse.ok("Funds added successfully", txn));
    }

    /**
     * Retrieves the transaction statement for a specific account.
     *
     * <p>Transactions are returned ordered by date (newest first).
     * Verifies account ownership before returning data.
     *
     * @param accountNumber the account number to fetch statement for
     * @param auth the authenticated user's security context
     * @return response containing the transaction statement
     */
    @GetMapping("/statement/{accountNumber}")
    public ResponseEntity<ApiResponse<List<Transaction>>> statement(@PathVariable String accountNumber, Authentication auth) {
        accountService.verifyOwnership(auth.getName(), accountNumber);
        List<Transaction> statement = transactionService.getStatement(accountNumber);
        return ResponseEntity.ok(ApiResponse.ok("Statement fetched", statement));
    }
}
