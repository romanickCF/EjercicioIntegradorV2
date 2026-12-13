-- Esquema de la base de datos Trackly v3.0 (MySQL 8) para Hibernate (validate)
CREATE DATABASE IF NOT EXISTS integrador;
USE integrador;
CREATE TABLE IF NOT EXISTS empresa (
                                       id             BIGINT AUTO_INCREMENT PRIMARY KEY,
                                       nombre         VARCHAR(100) NOT NULL,
                                       sector         VARCHAR(100) NULL,
                                       web            VARCHAR(200) NULL,
                                       fechaRegistro  DATE NOT NULL
) DEFAULT CHARSET = utf8mb4;
CREATE TABLE IF NOT EXISTS oferta (
                                      id                BIGINT AUTO_INCREMENT PRIMARY KEY,
                                      id_empresa        BIGINT NOT NULL,
                                      titulo            VARCHAR(150) NOT NULL,
                                      descripcion       TEXT NULL,
                                      estado            VARCHAR(20) NOT NULL,
                                      fechaPostulacion  DATE NOT NULL,
                                      enlace            VARCHAR(300) NULL,
                                      salario           DECIMAL(10,2) NULL,
                                      CONSTRAINT fk_oferta_empresa_v2 FOREIGN KEY (id_empresa) REFERENCES empresa (id),
                                      CONSTRAINT ck_oferta_estado CHECK (estado IN ('pendiente','entrevista','rechazado','aceptado'))
) DEFAULT CHARSET = utf8mb4;
CREATE TABLE IF NOT EXISTS entrevista (
                                          id         BIGINT AUTO_INCREMENT PRIMARY KEY,
                                          id_oferta  BIGINT NOT NULL,
                                          fecha      DATETIME NOT NULL,
                                          tipo       VARCHAR(50) NULL,
                                          notas      TEXT NULL,
                                          resultado  VARCHAR(50) NULL,
                                          CONSTRAINT fk_entrevista_oferta_v2 FOREIGN KEY (id_oferta) REFERENCES oferta (id) ON DELETE CASCADE
) DEFAULT CHARSET = utf8mb4;
CREATE TABLE IF NOT EXISTS nota (
                                    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
                                    id_oferta      BIGINT NOT NULL,
                                    texto          TEXT NOT NULL,
                                    fechaCreacion  DATETIME NOT NULL,
                                    CONSTRAINT fk_nota_oferta FOREIGN KEY (id_oferta) REFERENCES oferta (id) ON DELETE CASCADE
) DEFAULT CHARSET = utf8mb4;
CREATE TABLE IF NOT EXISTS contacto (
                                        id          BIGINT AUTO_INCREMENT PRIMARY KEY,
                                        id_empresa  BIGINT NOT NULL,
                                        nombre      VARCHAR(100) NOT NULL,
                                        cargo       VARCHAR(100) NULL,
                                        email       VARCHAR(150) NULL,
                                        telefono    VARCHAR(30) NULL,
                                        CONSTRAINT fk_contacto_empresa FOREIGN KEY (id_empresa) REFERENCES empresa (id) ON DELETE CASCADE
) DEFAULT CHARSET = utf8mb4;