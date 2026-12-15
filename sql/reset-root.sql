-- ============================================================
--  Fix MySQL access for the IP Management System
--  This file is executed automatically by FIX-MYSQL-PASSWORD.bat
--  It sets the local root password to: 123123
-- ============================================================
ALTER USER 'root'@'localhost' IDENTIFIED BY '123123';
FLUSH PRIVILEGES;
