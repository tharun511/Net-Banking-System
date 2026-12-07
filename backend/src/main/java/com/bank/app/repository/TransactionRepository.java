package com.bank.app.repository;

import com.bank.app.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Transaction} entities.
 * <p>
 * Provides CRUD operations and lookup methods for transaction data access.
 */
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Finds all transactions involving a specific account (as either source or destination),
     * ordered by transaction date in descending order (newest first).
     *
     * @param fromAccount the source account number
     * @param toAccount   the destination account number
     * @return a list of transactions for the account, newest first
     */
    List<Transaction> findByFromAccountOrToAccountOrderByTransactionDateDesc(String fromAccount, String toAccount);
}
