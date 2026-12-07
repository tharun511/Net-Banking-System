package com.bank.app.service;

import com.bank.app.entity.Account;
import com.bank.app.entity.User;
import com.bank.app.repository.AccountRepository;
import com.bank.app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AccountService}.
 * <p>
 * Covers account listing, account lookup by number, ownership verification,
 * and not-found error handling.
 */
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AccountService accountService;

    private User testUser;
    private Account testAccount;

    /**
     * Sets up test fixtures before each test: a test user and a test account
     * owned by that user.
     */
    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        testAccount = new Account();
        testAccount.setId(1L);
        testAccount.setAccountNumber("123456789012345");
        testAccount.setBalance(new BigDecimal("1000.00"));
        testAccount.setUser(testUser);
    }

    /**
     * Verifies that fetching accounts for a user returns all their accounts.
     */
    @Test
    void getAccountsForUser_ReturnsUserAccounts() {
        // Arrange
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(accountRepository.findByUserId(1L)).thenReturn(Arrays.asList(testAccount));

        // Act
        List<Account> accounts = accountService.getAccountsForUser("testuser");

        // Assert
        assertEquals(1, accounts.size());
        assertEquals("123456789012345", accounts.get(0).getAccountNumber());
    }

    /**
     * Verifies that fetching an account by number returns the correct account.
     */
    @Test
    void getAccountByNumber_ReturnsAccount() {
        // Arrange
        when(accountRepository.findByAccountNumber("123456789012345")).thenReturn(Optional.of(testAccount));

        // Act
        Account account = accountService.getAccountByNumber("123456789012345");

        // Assert
        assertEquals("123456789012345", account.getAccountNumber());
    }

    /**
     * Verifies that fetching a non-existent account throws an exception.
     */
    @Test
    void getAccountByNumber_AccountNotFound_ThrowsException() {
        // Arrange
        when(accountRepository.findByAccountNumber("nonexistent")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> accountService.getAccountByNumber("nonexistent"));
    }

    /**
     * Verifies that ownership verification passes when the account belongs to the user.
     */
    @Test
    void verifyOwnership_AccountBelongsToUser_Returns() {
        // Arrange
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(accountRepository.findByAccountNumber("123456789012345")).thenReturn(Optional.of(testAccount));

        // Act & Assert - should not throw
        assertDoesNotThrow(() -> accountService.verifyOwnership("testuser", "123456789012345"));
    }

    /**
     * Verifies that ownership verification fails when the account belongs to a
     * different user.
     */
    @Test
    void verifyOwnership_AccountNotBelongsToUser_ThrowsException() {
        // Arrange
        User otherUser = new User();
        otherUser.setId(999L);

        Account otherAccount = new Account();
        otherAccount.setId(2L);
        otherAccount.setUser(otherUser);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(accountRepository.findByAccountNumber("otheraccount")).thenReturn(Optional.of(otherAccount));

        // Act & Assert
        SecurityException ex = assertThrows(SecurityException.class,
            () -> accountService.verifyOwnership("testuser", "otheraccount"));

        assertTrue(ex.getMessage().contains("does not belong to the logged-in user"));
    }
}