package com.bank.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Tharun Net Banking Spring Boot application.
 * <p>
 * This class is annotated with {@link SpringBootApplication} which enables
 * component scanning, auto-configuration, and property support for the banking
 * application context.
 */
@SpringBootApplication
public class OnlineBankingApplication {

    /**
     * Starts the Spring Boot application context.
     *
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) {
        SpringApplication.run(OnlineBankingApplication.class, args);
    }
}
