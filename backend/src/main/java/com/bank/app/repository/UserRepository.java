package com.bank.app.repository;

import com.bank.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link User} entities.
 * <p>
 * Provides CRUD operations and lookup methods for user authentication and
 * profile management.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by their username.
     *
     * @param username the username to search for
     * @return an {@link Optional} containing the user if found, or empty if not
     */
    Optional<User> findByUsername(String username);

    /**
     * Finds a user by their customer ID.
     *
     * @param customerId the customer ID to search for
     * @return an {@link Optional} containing the user if found, or empty if not
     */
    Optional<User> findByCustomerId(String customerId);

    /**
     * Checks whether a username already exists.
     *
     * @param username the username to check
     * @return true if the username exists, false otherwise
     */
    boolean existsByUsername(String username);

    /**
     * Checks whether an email address already exists.
     *
     * @param email the email address to check
     * @return true if the email exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Checks whether a mobile number already exists.
     *
     * @param mobile the mobile number to check
     * @return true if the mobile number exists, false otherwise
     */
    boolean existsByMobile(String mobile);
}
