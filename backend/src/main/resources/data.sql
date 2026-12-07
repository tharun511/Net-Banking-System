-- ============================================================
-- Online Banking System - Sample Seed Data (H2)
-- Passwords are BCrypt hashes. Default password for all users: Passw0rd!23
-- ============================================================

-- User 1: John Doe
INSERT INTO users (id, customer_id, username, password, full_name, email, mobile, role, status)
VALUES (1, 'TBN20260001', 'johndoe', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.aOy6.Xqt8F.fOy', 'John Doe', 'john@example.com', '9876543210', 'CUSTOMER', 'ACTIVE');

-- User 2: Jane Smith (beneficiary for transfers)
INSERT INTO users (id, customer_id, username, password, full_name, email, mobile, role, status)
VALUES (2, 'TBN20260002', 'janesmith', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.aOy6.Xqt8F.fOy', 'Jane Smith', 'jane@example.com', '9876543211', 'CUSTOMER', 'ACTIVE');

-- User 3: Tharun (the main user)
INSERT INTO users (id, customer_id, username, password, full_name, email, mobile, role, status)
VALUES (3, 'TBN20260003', 'tharun', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.aOy6.Xqt8F.fOy', 'Tharun', 'tharun@example.com', '9876543212', 'CUSTOMER', 'ACTIVE');

-- Account for John Doe (Savings)
INSERT INTO accounts (id, account_number, ifsc_code, account_type, balance, status, opened_at, user_id)
VALUES (1, '123456789012345', 'TNBN0800001', 'SAVINGS', 100000.00, 'ACTIVE', CURRENT_TIMESTAMP(), 1);

-- Account for Jane Smith (Savings) - this can be used as a beneficiary
INSERT INTO accounts (id, account_number, ifsc_code, account_type, balance, status, opened_at, user_id)
VALUES (2, '374155013450750', 'TNBN0800001', 'SAVINGS', 50000.00, 'ACTIVE', CURRENT_TIMESTAMP(), 2);

-- Account for Tharun (Savings)
INSERT INTO accounts (id, account_number, ifsc_code, account_type, balance, status, opened_at, user_id)
VALUES (3, '987654321098765', 'TNBN0800001', 'SAVINGS', 75000.00, 'ACTIVE', CURRENT_TIMESTAMP(), 3);