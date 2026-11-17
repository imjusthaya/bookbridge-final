-- ======================================================================
-- BookBridge sample data (fictional people, MariaDB 10.4, XAMPP + phpMyAdmin)
-- Run this ONCE, right after importing schema.sql. All names are made up.
-- HOW TO RUN: phpMyAdmin > click bookbridge_db > Import tab > choose this file > Import.
-- Run it on an EMPTY database. If you get "Duplicate entry", the data is already there;
-- to start again, import schema.sql first (that wipes everything), then this file.
-- Book codes are sample codes in the project's own style, not real ISBNs.
-- The numbers match the app's rules: copies available = total copies minus active loans,
-- due date = issue date + days, late days and fee are worked out the same way the app does it
-- (Student 5.00 per day, Faculty 2.00, Guest 10.00). The system date for the demo is about 2026-11-17,
-- so loans 16 and 21 show as overdue.
-- ======================================================================
SET NAMES utf8mb4;
USE bookbridge_db;

INSERT INTO members (member_id, full_name, member_type) VALUES
('S-001', 'Maria Angelica Dela Cruz', 'STUDENT'),
('S-002', 'Juan Miguel Reyes', 'STUDENT'),
('S-003', 'Katrina Mae Santos', 'STUDENT'),
('S-004', 'John Paul Bautista', 'STUDENT'),
('S-005', 'Jasmine Nicole Villanueva', 'STUDENT'),
('S-006', 'Mark Anthony Ramos', 'STUDENT'),
('S-007', 'Bianca Louise Mendoza', 'STUDENT'),
('S-008', 'Niño Joaquin Peña', 'STUDENT'),
('S-009', 'Princess Joy Garcia', 'STUDENT'),
('S-010', 'Gabriel Antonio Navarro', 'STUDENT'),
('F-001', 'Dr. Rosario Villareal', 'FACULTY'),
('F-002', 'Prof. Eduardo Manalo', 'FACULTY'),
('F-003', 'Engr. Lourdes Fernandez', 'FACULTY'),
('G-001', 'Teresita Castillo', 'GUEST'),
('G-002', 'Ricardo Pascual', 'GUEST');

INSERT INTO books (isbn, title, total_copies, available_copies) VALUES
('978-0001', 'Noli Me Tangere', 3, 2),
('978-0002', 'El Filibusterismo', 3, 2),
('978-0003', 'Florante at Laura', 2, 2),
('978-0004', 'Ibong Adarna', 2, 1),
('978-0005', 'Mga Ibong Mandaragit', 1, 0),
('978-0006', 'Java Fundamentals', 3, 1),
('978-0007', 'Data Structures and Algorithms', 2, 1),
('978-0008', 'Database Systems', 2, 2),
('978-0009', 'Object-Oriented Programming in Java', 2, 1),
('978-0010', 'Software Engineering Basics', 1, 0),
('978-0011', 'Philippine History and Government', 4, 3),
('978-0012', 'Mga Kuwentong Bayan ng Pilipinas', 2, 1),
('978-0013', 'Discrete Mathematics', 1, 0),
('978-0014', 'Technical Writing for Students', 2, 1);

INSERT INTO loans (loan_id, member_id, isbn, requested_days, status, issue_date, due_date, return_date, late_days, fee_amount) VALUES
(1, 'S-001', '978-0001', 14, 'RETURNED', '2026-10-05', '2026-10-19', '2026-10-18', 0, 0.00),
(2, 'S-002', '978-0006', 14, 'RETURNED', '2026-10-06', '2026-10-20', '2026-10-24', 4, 20.00),
(3, 'S-003', '978-0003', 7, 'RETURNED', '2026-10-12', '2026-10-19', '2026-10-19', 0, 0.00),
(4, 'F-001', '978-0008', 30, 'RETURNED', '2026-09-28', '2026-10-28', '2026-11-02', 5, 10.00),
(5, 'G-001', '978-0004', 7, 'RETURNED', '2026-10-20', '2026-10-27', '2026-10-30', 3, 30.00),
(6, 'S-004', '978-0011', 14, 'RETURNED', '2026-10-15', '2026-10-29', '2026-10-28', 0, 0.00),
(7, 'S-005', '978-0007', 10, 'RETURNED', '2026-10-22', '2026-11-01', '2026-11-01', 0, 0.00),
(8, 'F-002', '978-0001', 21, 'RETURNED', '2026-10-10', '2026-10-31', '2026-10-30', 0, 0.00),
(9, 'S-006', '978-0002', 14, 'RETURNED', '2026-10-26', '2026-11-09', '2026-11-12', 3, 15.00),
(10, 'S-001', '978-0002', 14, 'ACTIVE', '2026-11-10', '2026-11-24', NULL, 0, 0.00),
(11, 'S-001', '978-0006', 14, 'ACTIVE', '2026-11-12', '2026-11-26', NULL, 0, 0.00),
(12, 'S-002', '978-0013', 14, 'ACTIVE', '2026-11-11', '2026-11-25', NULL, 0, 0.00),
(13, 'S-003', '978-0001', 7, 'ACTIVE', '2026-11-13', '2026-11-20', NULL, 0, 0.00),
(14, 'S-004', '978-0006', 14, 'ACTIVE', '2026-11-14', '2026-11-28', NULL, 0, 0.00),
(15, 'S-007', '978-0010', 14, 'ACTIVE', '2026-11-09', '2026-11-23', NULL, 0, 0.00),
(16, 'S-008', '978-0005', 10, 'ACTIVE', '2026-11-02', '2026-11-12', NULL, 0, 0.00),
(17, 'F-001', '978-0007', 30, 'ACTIVE', '2026-11-03', '2026-12-03', NULL, 0, 0.00),
(18, 'F-001', '978-0009', 30, 'ACTIVE', '2026-11-05', '2026-12-05', NULL, 0, 0.00),
(19, 'F-003', '978-0011', 21, 'ACTIVE', '2026-11-06', '2026-11-27', NULL, 0, 0.00),
(20, 'G-002', '978-0012', 7, 'ACTIVE', '2026-11-10', '2026-11-17', NULL, 0, 0.00),
(21, 'S-009', '978-0014', 14, 'ACTIVE', '2026-10-30', '2026-11-13', NULL, 0, 0.00),
(22, 'S-010', '978-0004', 14, 'ACTIVE', '2026-11-15', '2026-11-29', NULL, 0, 0.00);

INSERT INTO reservations (reservation_id, member_id, isbn, status, created_at) VALUES
(1, 'S-004', '978-0006', 'FULFILLED', '2026-10-08 10:20:00'),
(2, 'S-010', '978-0010', 'CANCELLED', '2026-11-10 13:05:00'),
(3, 'S-005', '978-0013', 'WAITING', '2026-11-12 09:00:00'),
(4, 'S-006', '978-0013', 'WAITING', '2026-11-13 14:30:00'),
(5, 'G-001', '978-0005', 'WAITING', '2026-11-14 11:45:00'),
(6, 'F-002', '978-0010', 'WAITING', '2026-11-15 10:15:00');
