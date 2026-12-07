package com.bank.app.repository;

import com.bank.app.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Account} entities.
 * <p>
 * Provides CRUD operations and custom lookup methods for account data access.
 */
public interface AccountRepository extends JpaRepository<Account, Long> {

    /**
     * Finds an account by its account number.
     *
     * @param accountNumber the account number to search for
     * @return an {@link Optional} containing the account if found, or empty if not
     */
    Optional<Account> findByAccountNumber(String accountNumber);

    /**
     * Finds all accounts belonging to a specific user.
     *
     * @param userId the ID of the user
     * @return a list of accounts owned by the user
     */
    List<Account> findByUserId(Long userId);
}
