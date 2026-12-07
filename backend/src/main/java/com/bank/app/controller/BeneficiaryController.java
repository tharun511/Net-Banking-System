package com.bank.app.controller;

import com.bank.app.dto.ApiResponse;
import com.bank.app.dto.BeneficiaryRequest;
import com.bank.app.entity.Beneficiary;
import com.bank.app.service.BeneficiaryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller for beneficiary/payee management.
 *
 * <p>Allows users to add, list, and delete saved beneficiaries for fund transfers.
 */
@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    /**
     * Constructs a new BeneficiaryController with the beneficiary service.
     *
     * @param beneficiaryService the beneficiary service for data operations
     */
    public BeneficiaryController(BeneficiaryService beneficiaryService) {
        this.beneficiaryService = beneficiaryService;
    }

    /**
     * Lists all beneficiaries saved by the logged-in user.
     *
     * @param auth the authenticated user's security context
     * @return response containing list of saved beneficiaries
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Beneficiary>>> list(Authentication auth) {
        List<Beneficiary> beneficiaries = beneficiaryService.list(auth.getName());
        return ResponseEntity.ok(ApiResponse.ok("Beneficiaries fetched", beneficiaries));
    }

    /**
     * Adds a new beneficiary for the logged-in user.
     *
     * <p>Validates that the account exists and is not the user's own account.
     *
     * @param req the beneficiary request containing payee details
     * @param auth the authenticated user's security context
     * @return response containing the newly created beneficiary
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Beneficiary>> add(@Valid @RequestBody BeneficiaryRequest req, Authentication auth) {
        Beneficiary beneficiary = beneficiaryService.add(auth.getName(), req);
        return ResponseEntity.ok(ApiResponse.ok("Beneficiary added successfully", beneficiary));
    }

    /**
     * Deletes a beneficiary by its ID.
     *
     * @param id the beneficiary ID to delete
     * @param auth the authenticated user's security context
     * @return response confirming deletion
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id, Authentication auth) {
        beneficiaryService.delete(auth.getName(), id);
        return ResponseEntity.ok(ApiResponse.ok("Beneficiary deleted successfully", null));
    }
}
