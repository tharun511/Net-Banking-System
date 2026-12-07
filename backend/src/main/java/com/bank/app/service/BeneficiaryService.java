package com.bank.app.service;

import com.bank.app.dto.BeneficiaryRequest;
import com.bank.app.entity.Beneficiary;
import com.bank.app.entity.User;
import com.bank.app.repository.BeneficiaryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for managing beneficiaries (saved payees).
 *
 * <p>Allows users to add, list, and delete beneficiaries for fund transfers.
 * In real banking systems, there's a cooling period before a payee can
 * receive funds; this implementation sets status to ACTIVE for demo purposes.
 */
@Service
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final AccountService accountService;

    /**
     * Constructs a new BeneficiaryService with required dependencies.
     *
     * @param beneficiaryRepository the beneficiary repository for data access
     * @param accountService the account service for user validation
     */
    public BeneficiaryService(BeneficiaryRepository beneficiaryRepository, AccountService accountService) {
        this.beneficiaryRepository = beneficiaryRepository;
        this.accountService = accountService;
    }

    /**
     * Retrieves all saved beneficiaries for the logged-in user.
     *
     * @param username the authenticated user's username
     * @return list of beneficiaries belonging to the user
     */
    public List<Beneficiary> list(String username) {
        User user = accountService.getUserByUsername(username);
        return beneficiaryRepository.findByUserId(user.getId());
    }

    /**
     * Adds a new beneficiary for the logged-in user.
     *
     * <p>Validates that the account exists and is not the user's own account.
     * The beneficiary is marked as ACTIVE immediately for this demo;
     * real banking systems enforce a cooling period before transfers.
     *
     * @param username the authenticated user's username
     * @param req the beneficiary request containing payee details
     * @return the newly created beneficiary record
     * @throws IllegalArgumentException if trying to add own account or validation fails
     */
    public Beneficiary add(String username, BeneficiaryRequest req) {
        User user = accountService.getUserByUsername(username);

        validateBeneficiaryEligibility(username, req);

        Beneficiary beneficiary = buildBeneficiary(req, user);
        return beneficiaryRepository.save(beneficiary);
    }

    /**
     * Deletes a beneficiary by ID.
     *
     * @param username the authenticated user's username
     * @param beneficiaryId the ID of the beneficiary to delete
     * @throws IllegalArgumentException if beneficiary is not found or doesn't belong to user
     */
    public void delete(String username, Long beneficiaryId) {
        User user = accountService.getUserByUsername(username);
        Beneficiary beneficiary = beneficiaryRepository.findById(beneficiaryId)
                .orElseThrow(() -> new IllegalArgumentException("Beneficiary not found"));

        if (!beneficiary.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("You can only delete your own beneficiaries");
        }

        beneficiaryRepository.delete(beneficiary);
    }

    // Helper methods for better readability

    private void validateBeneficiaryEligibility(String username, BeneficiaryRequest req) {
        if (accountService.isOwnerOfAccount(username, req.getAccountNumber())) {
            throw new IllegalArgumentException("Cannot add your own account as a beneficiary");
        }

        if (!accountService.accountExists(req.getAccountNumber())) {
            throw new IllegalArgumentException(
                "The account number " + req.getAccountNumber() + " is not a valid bank account in our system. " +
                "The beneficiary must be an existing bank customer.");
        }

        User user = accountService.getUserByUsername(username);
        if (beneficiaryRepository.existsByUserIdAndAccountNumber(user.getId(), req.getAccountNumber())) {
            throw new IllegalArgumentException("This beneficiary already exists for your account");
        }
    }

    private Beneficiary buildBeneficiary(BeneficiaryRequest req, User user) {
        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setNickname(req.getNickname());
        beneficiary.setAccountNumber(req.getAccountNumber());
        beneficiary.setIfscCode(req.getIfscCode());

        // Bank name is optional - use default if not provided
        String bankName = req.getBankName();
        beneficiary.setBankName((bankName != null && !bankName.isBlank())
                ? bankName
                : "Tharun Net Banking");

        // Real net-banking systems enforce a cooling period (30 min - 24 hrs)
        // before a newly added payee can receive funds.
        // For this demo, we mark the beneficiary as ACTIVE immediately.
        beneficiary.setStatus("ACTIVE");
        beneficiary.setUser(user);

        return beneficiary;
    }
}
