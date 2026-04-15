CREATE DATABASE IF NOT EXISTS board;

CREATE USER IF NOT EXISTS 'board'@'%' IDENTIFIED BY 'board';
ALTER USER 'board'@'%' IDENTIFIED BY 'board';
GRANT ALL PRIVILEGES ON board.* TO 'board'@'%';
GRANT SELECT (User, Host) ON mysql.user TO 'board'@'%';

FLUSH PRIVILEGES;
