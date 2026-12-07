-- ============================================================
-- Online Banking System - Database Schema (MySQL 8+)
-- Run this manually if you prefer NOT to rely on
-- spring.jpa.hibernate.ddl-auto=update to create the tables.
-- ============================================================

CREATE DATABASE IF NOT EXISTS bankdb;
USE bankdb;

-- ---------- USERS ----------
CREATE TABLE IF NOT EXISTS users (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id           VARCHAR(20)  NOT NULL UNIQUE,
    username              VARCHAR(50)  NOT NULL UNIQUE,
    password              VARCHAR(100) NOT NULL,          -- BCrypt hash
    full_name             VARCHAR(100) NOT NULL,
    email                 VARCHAR(100) NOT NULL UNIQUE,
    mobile                VARCHAR(10)  NOT NULL UNIQUE,
    pan_number            VARCHAR(20),
    role                  VARCHAR(20)  NOT NULL DEFAULT 'CUSTOMER',
    status                VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',   -- ACTIVE, LOCKED
    failed_login_attempts INT          NOT NULL DEFAULT 0,
    created_at            DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------- ACCOUNTS ----------
CREATE TABLE IF NOT EXISTS accounts (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20)    NOT NULL UNIQUE,
    ifsc_code      VARCHAR(11)    NOT NULL DEFAULT 'TNBN0800001',
    account_type   VARCHAR(20)    NOT NULL DEFAULT 'SAVINGS',   -- SAVINGS, CURRENT
    balance        DECIMAL(15,2)  NOT NULL DEFAULT 0.00,
    status         VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',
    opened_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    user_id        BIGINT         NOT NULL,
    CONSTRAINT fk_accounts_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_balance_non_negative CHECK (balance >= 0)
) ENGINE=InnoDB;

-- ---------- TRANSACTIONS ----------
CREATE TABLE IF NOT EXISTS transactions (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference_number  VARCHAR(30)   NOT NULL UNIQUE,
    from_account      VARCHAR(20)   NOT NULL,
    to_account        VARCHAR(20)   NOT NULL,
    amount            DECIMAL(15,2) NOT NULL,
    balance_after     DECIMAL(15,2) NOT NULL,
    transaction_type  VARCHAR(20)   NOT NULL,   -- NEFT, IMPS, SELF_TRANSFER
    status            VARCHAR(20)   NOT NULL DEFAULT 'SUCCESS',
    remarks           VARCHAR(255),
    beneficiary_name  VARCHAR(100),
    transaction_date  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_from_account (from_account),
    INDEX idx_to_account (to_account)
) ENGINE=InnoDB;

-- ---------- BENEFICIARIES (saved payees) ----------
CREATE TABLE IF NOT EXISTS beneficiaries (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    nickname        VARCHAR(100)  NOT NULL,
    account_number  VARCHAR(20)   NOT NULL,
    ifsc_code       VARCHAR(11)   NOT NULL,
    bank_name       VARCHAR(100)  NOT NULL DEFAULT 'Tharun Net Banking',
    status          VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE',
    added_at        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    user_id         BIGINT        NOT NULL,
    CONSTRAINT fk_beneficiaries_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uq_user_account UNIQUE (user_id, account_number)
) ENGINE=InnoDB;

-- ---------- Sample seed data (optional, for quick manual testing) ----------
-- Password for both demo users below is: Passw0rd!23   (BCrypt hash shown is illustrative -
-- generate your own with the app's /api/auth/register endpoint instead of relying on this hash).
-- INSERT INTO users (customer_id, username, password, full_name, email, mobile, role)
-- VALUES ('TBN100000001', 'demo_user', '$2a$12$replace_with_real_bcrypt_hash', 'Demo User', 'demo@example.com', '9999999999', 'CUSTOMER');
