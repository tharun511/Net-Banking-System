package com.bank.app.service;

import com.bank.app.dto.DepositRequest;
import com.bank.app.dto.TransferRequest;
import com.bank.app.entity.Account;
import com.bank.app.entity.Transaction;
import com.bank.app.entity.User;
import com.bank.app.repository.AccountRepository;
import com.bank.app.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;
import java.util.Random;

/**
 * Service for handling financial transactions.
 *
 * <p>Supports fund transfers, deposits, and statement retrieval.
 * Implements synchronized locking to prevent double-spending in single-instance use.
 * For multi-instance deployments, use DB-level pessimistic locking (SELECT ... FOR UPDATE).
 */
@Service
public class TransactionService {

    // Daily transaction limits similar to real banking limits
    private static final BigDecimal DAILY_LIMIT = new BigDecimal("200000");
    private static final BigDecimal MAX_DEPOSIT = new BigDecimal("500000");

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final Random random = new SecureRandom();

    /**
     * Constructs a new TransactionService with required dependencies.
     *
     * @param accountRepository the account repository for data access
     * @param transactionRepository the transaction repository for data access
     * @param accountService the account service for user validation
     */
    public TransactionService(AccountRepository accountRepository, TransactionRepository transactionRepository,
                              AccountService accountService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
    }

    /**
     * Transfers funds from one account to another.
     *
     * <p>Uses synchronized locking on account pair to prevent double-spending.
     * Validates ownership of source account and sufficient balance before processing.
     *
     * @param username the authenticated user's username
     * @param req the transfer request with account details and amount
     * @return the completed transaction record
     * @throws IllegalArgumentException if transfer is invalid (same account, limit exceeded)
     * @throws IllegalStateException if source account is inactive or has insufficient balance
     */
    @Transactional
    public Transaction transfer(String username, TransferRequest req) {
        validateTransferRequest(req);
        accountService.verifyOwnership(username, req.getFromAccount());

        String lockKey = createLockKey(req.getFromAccount(), req.getToAccount());

        synchronized (lockKey.intern()) {
            return executeTransfer(req);
        }
    }

    /**
     * Adds funds to the user's own account from an external source.
     *
     * <p>Simulates a real deposit via UPI, debit card, or other bank net-banking.
     *
     * @param username the authenticated user's username
     * @param req the deposit request with account number and amount
     * @return the completed transaction record
     * @throws IllegalArgumentException if deposit amount exceeds limit or account not found
     * @throws IllegalStateException if account is not active
     */
    @Transactional
    public Transaction deposit(String username, DepositRequest req) {
        validateDepositRequest(req);
        accountService.verifyOwnership(username, req.getAccountNumber());

        synchronized (req.getAccountNumber().intern()) {
            return executeDeposit(req, username);
        }
    }

    /**
     * Retrieves the transaction statement for a specific account.
     * Returns transactions ordered by date (newest first).
     *
     * @param accountNumber the account number to fetch statement for
     * @return list of transactions involving the account
     */
    public List<Transaction> getStatement(String accountNumber) {
        return transactionRepository.findByFromAccountOrToAccountOrderByTransactionDateDesc(
                accountNumber, accountNumber);
    }

    // Helper methods for better readability

    private void validateTransferRequest(TransferRequest req) {
        if (req.getFromAccount().equals(req.getToAccount())) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        if (req.getAmount().compareTo(DAILY_LIMIT) > 0) {
            throw new IllegalArgumentException("Amount exceeds the per-transaction limit of Rs. " + DAILY_LIMIT);
        }
    }

    private void validateDepositRequest(DepositRequest req) {
        if (req.getAmount().compareTo(MAX_DEPOSIT) > 0) {
            throw new IllegalArgumentException(
                "Amount exceeds the per-transaction deposit limit of Rs. " + MAX_DEPOSIT);
        }
    }

    private String createLockKey(String account1, String account2) {
        return (account1.compareTo(account2) < 0)
                ? account1 + account2
                : account2 + account1;
    }

    private Transaction executeTransfer(TransferRequest req) {
        Account from = accountRepository.findByAccountNumber(req.getFromAccount())
                .orElseThrow(() -> new IllegalArgumentException("Source account not found"));
        Account to = accountRepository.findByAccountNumber(req.getToAccount())
                .orElseThrow(() -> new IllegalArgumentException("Beneficiary account not found"));

        validateAccountStatus(from);
        validateSufficientBalance(from, req.getAmount());

        // Perform the transfer: debit from, credit to
        from.setBalance(from.getBalance().subtract(req.getAmount()));
        to.setBalance(to.getBalance().add(req.getAmount()));
        accountRepository.save(from);
        accountRepository.save(to);

        Transaction txn = buildTransferTransaction(req, from.getAccountNumber(), to.getAccountNumber());
        return transactionRepository.save(txn);
    }

    private Transaction executeDeposit(DepositRequest req, String username) {
        Account account = accountRepository.findByAccountNumber(req.getAccountNumber())
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalStateException("Account is not active");
        }

        account.setBalance(account.getBalance().add(req.getAmount()));
        accountRepository.save(account);

        Transaction txn = buildDepositTransaction(req, account.getAccountNumber());
        return transactionRepository.save(txn);
    }

    private void validateAccountStatus(Account account) {
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalStateException("Source account is not active");
        }
    }

    private void validateSufficientBalance(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient balance");
        }
    }

    private Transaction buildTransferTransaction(TransferRequest req, String fromAccount, String toAccount) {
        Transaction txn = new Transaction();
        txn.setReferenceNumber(generateReferenceNumber());
        txn.setFromAccount(fromAccount);
        txn.setToAccount(toAccount);
        txn.setAmount(req.getAmount());
        txn.setBalanceAfter(accountRepository.findByAccountNumber(fromAccount).orElse(null).getBalance());
        txn.setTransactionType(req.getTransactionType());
        txn.setRemarks(req.getRemarks());
        txn.setBeneficiaryName(req.getBeneficiaryName());
        txn.setStatus("SUCCESS");
        return txn;
    }

    private Transaction buildDepositTransaction(DepositRequest req, String accountNumber) {
        Transaction txn = new Transaction();
        txn.setReferenceNumber(generateReferenceNumber());
        txn.setFromAccount(determineSource(req));
        txn.setToAccount(accountNumber);
        txn.setAmount(req.getAmount());
        Account account = accountRepository.findByAccountNumber(accountNumber).orElse(null);
        txn.setBalanceAfter(account != null ? account.getBalance() : BigDecimal.ZERO);
        txn.setTransactionType("ADD_FUNDS");
        txn.setRemarks(req.getRemarks() != null
                ? req.getRemarks()
                : "Funds added via " + determineSource(req));
        txn.setStatus("SUCCESS");
        return txn;
    }

    private String determineSource(DepositRequest req) {
        return (req.getSource() == null || req.getSource().isBlank())
                ? "EXTERNAL"
                : req.getSource();
    }

    /**
     * Generates a unique reference number for a transaction.
     * Format: TXN + timestamp + random suffix
     *
     * @return a unique transaction reference number
     */
    private String generateReferenceNumber() {
        return "TXN" + System.currentTimeMillis() + random.nextInt(1000);
    }
}
