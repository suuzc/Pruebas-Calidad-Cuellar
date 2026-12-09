CREATE DATABASE IF NOT EXISTS calidadSoftware2024
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE calidadSoftware2024;

CREATE TABLE IF NOT EXISTS Usuario (
    id INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_email (email)
);
