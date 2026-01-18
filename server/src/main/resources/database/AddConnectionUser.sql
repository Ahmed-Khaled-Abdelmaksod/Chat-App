DROP USER 'jconnect_user'@'localhost';
CREATE USER 'jconnect_user'@'localhost' IDENTIFIED BY '1234';
GRANT ALL PRIVILEGES ON jconnect_db.* TO 'jconnect_user'@'localhost';
SHOW GRANTS FOR 'jconnect_user'@'localhost';
FLUSH PRIVILEGES;