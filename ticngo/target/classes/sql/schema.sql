-- ===================================================
--  Tic'n Go — Script SQL de création de la base
--  Exécuter sur MySQL 8+
-- ===================================================

CREATE DATABASE IF NOT EXISTS ticngo
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE ticngo;

-- -----------------------------------------------
-- Lieux
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS venues (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(255) NOT NULL,
    address  TEXT,
    capacity INT
);

-- -----------------------------------------------
-- Tags
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS tags (
    id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    label VARCHAR(100) NOT NULL UNIQUE
);

-- -----------------------------------------------
-- Spectacles
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS shows (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    title             VARCHAR(255) NOT NULL,
    poster_url        VARCHAR(500),
    venue_id          BIGINT,
    duration_minutes  INT,
    short_description TEXT,
    long_description  TEXT,
    language          VARCHAR(50),
    min_age           INT,
    CONSTRAINT fk_show_venue FOREIGN KEY (venue_id) REFERENCES venues (id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS show_tags (
    show_id BIGINT NOT NULL,
    tag_id  BIGINT NOT NULL,
    PRIMARY KEY (show_id, tag_id),
    CONSTRAINT fk_showtag_show FOREIGN KEY (show_id) REFERENCES shows (id) ON DELETE CASCADE,
    CONSTRAINT fk_showtag_tag  FOREIGN KEY (tag_id)  REFERENCES tags (id)  ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS show_photos (
    show_id   BIGINT       NOT NULL,
    photo_url VARCHAR(500) NOT NULL,
    CONSTRAINT fk_photo_show FOREIGN KEY (show_id) REFERENCES shows (id) ON DELETE CASCADE
);

-- -----------------------------------------------
-- Séances
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS sessions (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    show_id          BIGINT   NOT NULL,
    date_time        DATETIME NOT NULL,
    total_seats      INT,
    available_seats  INT,
    CONSTRAINT fk_session_show FOREIGN KEY (show_id) REFERENCES shows (id) ON DELETE CASCADE
);

-- -----------------------------------------------
-- Clients
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS clients (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(255) NOT NULL,
    email   VARCHAR(255) NOT NULL UNIQUE,
    phone   VARCHAR(30),
    address TEXT
);

-- -----------------------------------------------
-- Administrateurs
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS admins (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    email    VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role     VARCHAR(20)  NOT NULL DEFAULT 'ADMIN'
);

-- -----------------------------------------------
-- Catégories de tarif
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS pricing_categories (
    id               BIGINT         AUTO_INCREMENT PRIMARY KEY,
    name             VARCHAR(100)   NOT NULL,
    description      TEXT,
    base_price       DECIMAL(8, 2)  NOT NULL,
    discount_percent INT            NOT NULL DEFAULT 0,
    final_price      DECIMAL(8, 2)  NOT NULL
);

-- -----------------------------------------------
-- Billets
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS tickets (
    id                   BIGINT         AUTO_INCREMENT PRIMARY KEY,
    ticket_number        VARCHAR(20)    NOT NULL UNIQUE,
    client_id            BIGINT         NOT NULL,
    session_id           BIGINT         NOT NULL,
    pricing_category_id  BIGINT         NOT NULL,
    price_paid           DECIMAL(8, 2)  NOT NULL,
    status               VARCHAR(20)    NOT NULL DEFAULT 'VALID',
    created_at           DATETIME       DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ticket_client   FOREIGN KEY (client_id)           REFERENCES clients            (id),
    CONSTRAINT fk_ticket_session  FOREIGN KEY (session_id)          REFERENCES sessions           (id),
    CONSTRAINT fk_ticket_pricing  FOREIGN KEY (pricing_category_id) REFERENCES pricing_categories (id)
);