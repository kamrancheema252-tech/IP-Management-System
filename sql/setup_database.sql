-- ============================================================
--  IP Management System - Database Setup
--  Run this file once in MySQL before starting the app.
--  Command:  mysql -u root -p < setup_database.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS ip_management;
USE ip_management;

-- Table that stores the IP records shown in the main window.
CREATE TABLE IF NOT EXISTS records (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    computer_name VARCHAR(100) NOT NULL,
    ip_address    VARCHAR(45)  NOT NULL UNIQUE,
    status        VARCHAR(50)  DEFAULT 'Assigned',
    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- Login users (the app also creates this table automatically,
-- but it is included here for completeness).
CREATE TABLE IF NOT EXISTS users (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE,
    password VARCHAR(50)
);

-- Default login account
INSERT INTO users (username, password) VALUES ('admin', '123123')
ON DUPLICATE KEY UPDATE password = '123123';

-- Optional sample data
INSERT IGNORE INTO records (computer_name, ip_address, status) VALUES
('PC-LAB-01', '192.168.1.10', 'Assigned'),
('PC-LAB-02', '192.168.1.11', 'Assigned'),
('PC-LAB-03', '192.168.1.12', 'Free');
