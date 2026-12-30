-- Banking Management System
-- 02_create_tables.sql
-- Run after 01_create_database.sql.
-- MySQL 8.x / InnoDB

USE banking_management;

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    mobile_number VARCHAR(15) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'CUSTOMER') NOT NULL DEFAULT 'CUSTOMER',
    status ENUM('ACTIVE', 'INACTIVE', 'BLOCKED') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT uq_users_mobile UNIQUE (mobile_number)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS accounts (
    account_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    account_number VARCHAR(20) NOT NULL,
    account_type ENUM('SAVINGS', 'CURRENT') NOT NULL,
    balance DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    status ENUM('ACTIVE', 'INACTIVE', 'CLOSED', 'FROZEN')
        NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT uq_accounts_account_number UNIQUE (account_number),
    CONSTRAINT fk_accounts_users
        FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT chk_accounts_balance CHECK (balance >= 0)

) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS bank_transactions (
    transaction_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    initiated_by BIGINT NOT NULL,
    reference_number VARCHAR(50) NOT NULL,
    transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'TRANSFER') NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    status ENUM('PENDING', 'SUCCESS', 'FAILED', 'REVERSED')
        NOT NULL DEFAULT 'PENDING',
    description VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT uq_transactions_reference UNIQUE (reference_number),
    CONSTRAINT fk_transactions_users
        FOREIGN KEY (initiated_by) REFERENCES users(user_id),
    CONSTRAINT chk_transactions_amount CHECK (amount > 0),

    INDEX idx_transactions_created_at (created_at),
    INDEX idx_transactions_status (status),
    INDEX idx_transactions_type (transaction_type)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transaction_entries (
    entry_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    transaction_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    entry_type ENUM('DEBIT', 'CREDIT') NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_entries_transactions
        FOREIGN KEY (transaction_id)
        REFERENCES bank_transactions(transaction_id),
    CONSTRAINT fk_entries_accounts
        FOREIGN KEY (account_id) REFERENCES accounts(account_id),
    CONSTRAINT chk_entries_amount CHECK (amount > 0),

    INDEX idx_entries_account_created (account_id, created_at)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transaction_audit (
    audit_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    transaction_id BIGINT NOT NULL,
    changed_by BIGINT NOT NULL,
    action VARCHAR(50) NOT NULL,
    old_status VARCHAR(20),
    new_status VARCHAR(20),
    remarks VARCHAR(255),
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_audit_transactions
        FOREIGN KEY (transaction_id)
        REFERENCES bank_transactions(transaction_id),
    CONSTRAINT fk_audit_users
        FOREIGN KEY (changed_by) REFERENCES users(user_id),

    INDEX idx_audit_changed_at (changed_at),
    INDEX idx_audit_changed_by (changed_by)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS account_number_sequence (
    sequence_name VARCHAR(50) PRIMARY KEY,
    next_number BIGINT NOT NULL
) ENGINE=InnoDB;

INSERT INTO account_number_sequence (sequence_name, next_number)
VALUES ('ACCOUNT', 100000000000)
ON DUPLICATE KEY UPDATE sequence_name = sequence_name;

-- Relationship summary:
-- users 1 ---- many accounts
-- users 1 ---- many bank_transactions (initiator)
-- bank_transactions 1 ---- many transaction_entries
-- accounts 1 ---- many transaction_entries
-- bank_transactions 1 ---- many transaction_audit
-- users 1 ---- many transaction_audit (actor)
