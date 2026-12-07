package com.bank.app.repository;

import com.bank.app.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Beneficiary} entities.
 * <p>
 * Provides CRUD operations and lookup methods for beneficiary/payee data access.
 */
public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

    /**
     * Finds all beneficiaries saved by a specific user.
     *
     * @param userId the ID of the user
     * @return a list of beneficiaries saved by the user
     */
    List<Beneficiary> findByUserId(Long userId);

    /**
     * Checks if a beneficiary with the given account number already exists for the user.
     *
     * @param userId the ID of the user
     * @param accountNumber the account number to check
     * @return true if the beneficiary already exists
     */
    boolean existsByUserIdAndAccountNumber(Long userId, String accountNumber);
}
