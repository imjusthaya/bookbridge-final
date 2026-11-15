-- ======================================================================
-- BookBridge database schema (MariaDB 10.4, XAMPP + phpMyAdmin)
-- Table and column names come from Amitie's bookbridge_db.sql.
-- Revised version: adds ENGINE/charset on every table, the CHECK rules,
-- CREATE DATABASE IF NOT EXISTS, and DROP TABLE IF EXISTS (child tables first).
--
-- HOW TO RUN: phpMyAdmin > Import tab (no database needs to be selected) > choose this file > Import.
-- WARNING: running this again DELETES all BookBridge data and rebuilds empty tables.
-- ======================================================================

CREATE DATABASE IF NOT EXISTS bookbridge_db
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bookbridge_db;

-- Child tables first, because they point to members and books.
DROP TABLE IF EXISTS reservations;
DROP TABLE IF EXISTS loans;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS members;

CREATE TABLE members (
  member_id   VARCHAR(20)  NOT NULL,
  full_name   VARCHAR(100) NOT NULL,
  member_type VARCHAR(10)  NOT NULL,
  PRIMARY KEY (member_id),
  CONSTRAINT chk_members_type CHECK (member_type IN ('STUDENT', 'FACULTY', 'GUEST')),
  CONSTRAINT chk_members_name CHECK (CHAR_LENGTH(TRIM(full_name)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE books (
  isbn             VARCHAR(20)  NOT NULL,
  title            VARCHAR(200) NOT NULL,
  total_copies     INT          NOT NULL,
  available_copies INT          NOT NULL,
  PRIMARY KEY (isbn),
  CONSTRAINT chk_books_total     CHECK (total_copies >= 1),
  CONSTRAINT chk_books_available CHECK (available_copies >= 0 AND available_copies <= total_copies),
  CONSTRAINT chk_books_title     CHECK (CHAR_LENGTH(TRIM(title)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE loans (
  loan_id        BIGINT        NOT NULL AUTO_INCREMENT,
  member_id      VARCHAR(20)   NOT NULL,
  isbn           VARCHAR(20)   NOT NULL,
  requested_days INT           NOT NULL,
  status         VARCHAR(10)   NOT NULL DEFAULT 'ACTIVE',
  issue_date     DATE          NOT NULL,
  due_date       DATE          NOT NULL,
  return_date    DATE          NULL,
  late_days      INT           NOT NULL DEFAULT 0,
  fee_amount     DECIMAL(8,2)  NOT NULL DEFAULT 0.00,
  PRIMARY KEY (loan_id),
  KEY fk_loans_member (member_id),
  KEY fk_loans_book (isbn),
  CONSTRAINT fk_loans_member FOREIGN KEY (member_id) REFERENCES members (member_id),
  CONSTRAINT fk_loans_book   FOREIGN KEY (isbn)      REFERENCES books (isbn),
  CONSTRAINT chk_loans_days   CHECK (requested_days BETWEEN 1 AND 30),
  CONSTRAINT chk_loans_status CHECK (status IN ('ACTIVE', 'RETURNED')),
  CONSTRAINT chk_loans_late   CHECK (late_days >= 0),
  CONSTRAINT chk_loans_fee    CHECK (fee_amount >= 0),
  CONSTRAINT chk_loans_dates  CHECK (due_date >= issue_date),
  CONSTRAINT chk_loans_return CHECK (
        (status = 'ACTIVE'   AND return_date IS NULL)
     OR (status = 'RETURNED' AND return_date IS NOT NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE reservations (
  reservation_id BIGINT       NOT NULL AUTO_INCREMENT,
  member_id      VARCHAR(20)  NOT NULL,
  isbn           VARCHAR(20)  NOT NULL,
  status         VARCHAR(10)  NOT NULL DEFAULT 'WAITING',
  created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (reservation_id),
  KEY fk_reservations_member (member_id),
  KEY fk_reservations_book (isbn),
  CONSTRAINT fk_reservations_member FOREIGN KEY (member_id) REFERENCES members (member_id),
  CONSTRAINT fk_reservations_book   FOREIGN KEY (isbn)      REFERENCES books (isbn),
  CONSTRAINT chk_reservations_status CHECK (status IN ('WAITING', 'FULFILLED', 'CANCELLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
