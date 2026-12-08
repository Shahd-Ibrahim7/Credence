-- Credence schema

CREATE TABLE IF NOT EXISTS accounts (
    account_no   INT          NOT NULL PRIMARY KEY,
    holder_name  VARCHAR(100) NOT NULL,
    balance      BIGINT       NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS transactions (
    transaction_no INT        NOT NULL PRIMARY KEY,
    account_no     INT        NOT NULL,
    type           VARCHAR(10) NOT NULL,
    amount         BIGINT     NOT NULL,
    status         VARCHAR(10) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS teller_queue (
    position   INT         NOT NULL PRIMARY KEY,
    account_no INT         NOT NULL,
    type       VARCHAR(10) NOT NULL,
    amount     BIGINT      NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS undo_stack (
    position       INT NOT NULL PRIMARY KEY,
    transaction_no INT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS bank_state (
    id                  TINYINT NOT NULL PRIMARY KEY,
    next_account_no     INT     NOT NULL,
    next_transaction_no INT     NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;