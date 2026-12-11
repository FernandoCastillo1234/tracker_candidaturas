CREATE DATABASE IF NOT EXISTS tracker_candidaturas
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE tracker_candidaturas;

CREATE TABLE IF NOT EXISTS empresa (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nombre        VARCHAR(100) NOT NULL,
    sector        VARCHAR(100),
    web           VARCHAR(255),
    fechaRegistro DATE NOT NULL,
    CONSTRAINT uk_empresa_nombre UNIQUE (nombre)
);

CREATE TABLE IF NOT EXISTS contacto (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    id_empresa INT NOT NULL,
    nombre     VARCHAR(100) NOT NULL,
    cargo      VARCHAR(100),
    email      VARCHAR(150),
    telefono   VARCHAR(30),
    linkedin   VARCHAR(255),
    CONSTRAINT fk_contacto_empresa FOREIGN KEY (id_empresa) REFERENCES empresa (id)
);

CREATE TABLE IF NOT EXISTS oferta (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    id_empresa       INT NOT NULL,
    titulo           VARCHAR(150) NOT NULL,
    descripcion      TEXT,
    estado           VARCHAR(20) NOT NULL DEFAULT 'pendiente',
    fechaPostulacion DATE NOT NULL,
    enlace           VARCHAR(255),
    salario          DECIMAL(10, 2),
    CONSTRAINT fk_oferta_empresa FOREIGN KEY (id_empresa) REFERENCES empresa (id),
    CONSTRAINT ck_oferta_estado CHECK (estado IN ('pendiente', 'entrevista', 'rechazado', 'aceptado')),
    CONSTRAINT ck_oferta_salario CHECK (salario IS NULL OR salario >= 0)
);

CREATE TABLE IF NOT EXISTS entrevista (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    id_oferta INT NOT NULL,
    fecha     DATE NOT NULL,
    tipo      VARCHAR(20) NOT NULL,
    notas     TEXT,
    resultado VARCHAR(20) NOT NULL DEFAULT 'pendiente',
    CONSTRAINT fk_entrevista_oferta FOREIGN KEY (id_oferta) REFERENCES oferta (id),
    CONSTRAINT ck_entrevista_resultado CHECK (resultado IN ('pendiente', 'positivo', 'negativo'))
);

CREATE TABLE IF NOT EXISTS nota (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    id_oferta INT NOT NULL,
    texto     VARCHAR(1000) NOT NULL,
    fecha     DATETIME NOT NULL,
    CONSTRAINT fk_nota_oferta FOREIGN KEY (id_oferta) REFERENCES oferta (id)
);
