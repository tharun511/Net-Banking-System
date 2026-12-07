package com.bank.app.service;

import com.bank.app.dto.TransferRequest;
import com.bank.app.dto.DepositRequest;
import com.bank.app.entity.Account;
import com.bank.app.entity.Transaction;
import com.bank.app.entity.User;
import com.bank.app.repository.AccountRepository;
import com.bank.app.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link TransactionService}.
 * <p>
 * Covers fund transfers (same-account validation, limit check, successful
 * transfer) and deposits (valid amount success).
 */
@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountService accountService;

    @InjectMocks
    private TransactionService transactionService;

    private User testUser;
    private Account fromAccount;
    private Account toAccount;

    /**
     * Sets up test fixtures before each test: a test user, a source account
     * with Rs. 1000 balance, and a destination account with Rs. 500 balance.
     */
    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        fromAccount = new Account();
        fromAccount.setId(1L);
        fromAccount.setAccountNumber("123456789012345");
        fromAccount.setBalance(new BigDecimal("1000.00"));
        fromAccount.setStatus("ACTIVE");
        fromAccount.setUser(testUser);

        toAccount = new Account();
        toAccount.setId(2L);
        toAccount.setAccountNumber("987654321098765");
        toAccount.setBalance(new BigDecimal("500.00"));
        toAccount.setStatus("ACTIVE");
        toAccount.setUser(testUser);
    }

    /**
     * Verifies that transferring to the same account throws an exception.
     */
    @Test
    void transfer_SameAccount_ThrowsException() {
        // Arrange
        TransferRequest req = new TransferRequest();
        req.setFromAccount("123456789012345");
        req.setToAccount("123456789012345");
        req.setAmount(new BigDecimal("100.00"));
        req.setMpin("1234");

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> transactionService.transfer("testuser", req));
    }

    /**
     * Verifies that transferring an amount exceeding the daily limit
     * (Rs. 200,000) throws an exception.
     */
    @Test
    void transfer_AmountExceedsLimit_ThrowsException() {
        // Arrange
        TransferRequest req = new TransferRequest();
        req.setFromAccount("123456789012345");
        req.setToAccount("987654321098765");
        req.setAmount(new BigDecimal("300000.00")); // Exceeds Rs. 200000 limit
        req.setMpin("1234");

        // Act & Assert - limit check happens before ownership verification
        assertThrows(IllegalArgumentException.class,
            () -> transactionService.transfer("testuser", req));
    }

    /**
     * Verifies that a successful transfer debits the source account,
     * credits the destination account, and returns a SUCCESS transaction.
     */
    @Test
    void transfer_SufficientBalance_Success() {
        // Arrange
        TransferRequest req = new TransferRequest();
        req.setFromAccount("123456789012345");
        req.setToAccount("987654321098765");
        req.setAmount(new BigDecimal("100.00"));
        req.setMpin("1234");
        req.setTransactionType("IMPS");
        req.setRemarks("Test transfer");
        req.setBeneficiaryName("Test Beneficiary");

        when(accountRepository.findByAccountNumber("123456789012345")).thenReturn(Optional.of(fromAccount));
        when(accountRepository.findByAccountNumber("987654321098765")).thenReturn(Optional.of(toAccount));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction t = invocation.getArgument(0);
            t.setId(1L);
            return t;
        });

        // Act
        Transaction result = transactionService.transfer("testuser", req);

        // Assert
        assertNotNull(result);
        assertEquals("123456789012345", result.getFromAccount());
        assertEquals("987654321098765", result.getToAccount());
        assertEquals(new BigDecimal("900.00"), fromAccount.getBalance());
        assertEquals(new BigDecimal("600.00"), toAccount.getBalance());
        assertEquals("SUCCESS", result.getStatus());
        assertNotNull(result.getReferenceNumber());
    }

    /**
     * Verifies that a valid deposit credits the account and returns an
     * ADD_FUNDS transaction with the updated balance.
     */
    @Test
    void deposit_ValidAmount_Success() {
        // Arrange
        DepositRequest req = new DepositRequest();
        req.setAccountNumber("123456789012345");
        req.setAmount(new BigDecimal("500.00"));
        req.setSource("UPI");
        req.setRemarks("Test deposit");

        when(accountRepository.findByAccountNumber("123456789012345")).thenReturn(Optional.of(fromAccount));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction t = invocation.getArgument(0);
            t.setId(1L);
            return t;
        });

        // Act
        Transaction result = transactionService.deposit("testuser", req);

        // Assert
        assertNotNull(result);
        assertEquals("123456789012345", result.getToAccount());
        assertEquals("ADD_FUNDS", result.getTransactionType());
        assertEquals(new BigDecimal("1500.00"), fromAccount.getBalance());
    }
}