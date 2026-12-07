package com.bank.app.service;

import com.bank.app.dto.BeneficiaryRequest;
import com.bank.app.entity.Beneficiary;
import com.bank.app.entity.User;
import com.bank.app.repository.BeneficiaryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link BeneficiaryService}.
 * <p>
 * Covers listing beneficiaries, adding a new beneficiary, and deleting
 * an existing beneficiary (including the not-found case).
 */
@ExtendWith(MockitoExtension.class)
class BeneficiaryServiceTest {

    @Mock
    private BeneficiaryRepository beneficiaryRepository;

    @Mock
    private AccountService accountService;

    @InjectMocks
    private BeneficiaryService beneficiaryService;

    private User testUser;
    private Beneficiary beneficiary1;
    private Beneficiary beneficiary2;

    /**
     * Sets up test fixtures before each test: a test user and two test
     * beneficiaries owned by that user.
     */
    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        beneficiary1 = new Beneficiary();
        beneficiary1.setId(1L);
        beneficiary1.setNickname("Friend");
        beneficiary1.setAccountNumber("123456789012345");
        beneficiary1.setUser(testUser);

        beneficiary2 = new Beneficiary();
        beneficiary2.setId(2L);
        beneficiary2.setNickname("Family");
        beneficiary2.setAccountNumber("987654321098765");
        beneficiary2.setUser(testUser);
    }

    /**
     * Verifies that listing beneficiaries returns all beneficiaries for a user.
     */
    @Test
    void list_ReturnsUserBeneficiaries() {
        // Arrange
        when(accountService.getUserByUsername("testuser")).thenReturn(testUser);
        when(beneficiaryRepository.findByUserId(1L)).thenReturn(Arrays.asList(beneficiary1, beneficiary2));

        // Act
        List<Beneficiary> result = beneficiaryService.list("testuser");

        // Assert
        assertEquals(2, result.size());
        verify(beneficiaryRepository).findByUserId(1L);
    }

    /**
     * Verifies that adding a beneficiary creates the record with ACTIVE status.
     */
    @Test
    void add_CreatesBeneficiary() {
        // Arrange
        BeneficiaryRequest req = new BeneficiaryRequest();
        req.setNickname("New Friend");
        req.setAccountNumber("555555555555555");
        req.setIfscCode("UBIN0800001");
        req.setBankName("Test Bank");

        when(accountService.getUserByUsername("testuser")).thenReturn(testUser);
        when(accountService.accountExists("555555555555555")).thenReturn(true);
        when(beneficiaryRepository.save(any(Beneficiary.class))).thenAnswer(invocation -> {
            Beneficiary b = invocation.getArgument(0);
            b.setId(3L);
            return b;
        });

        // Act
        Beneficiary result = beneficiaryService.add("testuser", req);

        // Assert
        assertNotNull(result);
        assertEquals("New Friend", result.getNickname());
        assertEquals("555555555555555", result.getAccountNumber());
        assertEquals("Test Bank", result.getBankName());
        assertEquals("ACTIVE", result.getStatus());
        verify(beneficiaryRepository).save(any(Beneficiary.class));
    }

    /**
     * Verifies that adding a non-existent account as beneficiary throws an exception.
     */
    @Test
    void add_NonExistentAccount_ThrowsException() {
        // Arrange
        BeneficiaryRequest req = new BeneficiaryRequest();
        req.setNickname("Invalid Beneficiary");
        req.setAccountNumber("111111111111111");
        req.setIfscCode("UBIN0800001");

        when(accountService.getUserByUsername("testuser")).thenReturn(testUser);
        when(accountService.accountExists("111111111111111")).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> beneficiaryService.add("testuser", req));
        verify(beneficiaryRepository, never()).save(any(Beneficiary.class));
    }

    /**
     * Verifies that deleting a beneficiary removes it from the repository.
     */
    @Test
    void delete_DeletesBeneficiary() {
        // Arrange
        when(accountService.getUserByUsername("testuser")).thenReturn(testUser);
        when(beneficiaryRepository.findById(1L)).thenReturn(Optional.of(beneficiary1));

        // Act
        beneficiaryService.delete("testuser", 1L);

        // Assert
        verify(beneficiaryRepository).delete(beneficiary1);
    }

    /**
     * Verifies that deleting a non-existent beneficiary throws an exception.
     */
    @Test
    void delete_BeneficiaryNotFound_ThrowsException() {
        // Arrange
        when(accountService.getUserByUsername("testuser")).thenReturn(testUser);
        when(beneficiaryRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> beneficiaryService.delete("testuser", 999L));
        verify(beneficiaryRepository, never()).delete(any(Beneficiary.class));
    }

    /**
     * Verifies that deleting another user's beneficiary throws an exception.
     */
    @Test
    void delete_NotOwnedByUser_ThrowsException() {
        // Arrange
        User otherUser = new User();
        otherUser.setId(999L);
        otherUser.setUsername("otheruser");

        Beneficiary otherBeneficiary = new Beneficiary();
        otherBeneficiary.setId(2L);
        otherBeneficiary.setNickname("Their Beneficiary");
        otherBeneficiary.setUser(otherUser);

        when(accountService.getUserByUsername("testuser")).thenReturn(testUser);
        when(beneficiaryRepository.findById(2L)).thenReturn(Optional.of(otherBeneficiary));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> beneficiaryService.delete("testuser", 2L));
        verify(beneficiaryRepository, never()).delete(any(Beneficiary.class));
    }
}