-- ============================================================
-- Схема БД: Система туристического агентства
-- PostgreSQL — схема agency
-- ============================================================

-- Удаляем схему и пересоздаём
DROP SCHEMA IF EXISTS agency CASCADE;
CREATE SCHEMA agency;

-- ============================================================
-- 1. Типы туров
-- ============================================================
CREATE TABLE agency.tour_types (
    name                varchar(255) NOT NULL,
    difficult           SMALLINT NOT NULL
        CONSTRAINT chk_tour_types_difficult CHECK (difficult > 0 AND difficult <= 5),
    equipment_type      varchar(255),
    specialization      varchar(255),
    duration            INTERVAL NOT NULL,
    CONSTRAINT chk_duration CHECK (duration > INTERVAL '0 seconds'),
    max_num_of_tourists SMALLINT,
    CONSTRAINT chk_max_num_of_tourists_on_tour CHECK (max_num_of_tourists > 0),
    CONSTRAINT pk_tour_type PRIMARY KEY (name, difficult)
);

-- ============================================================
-- 2. Туристы
-- ============================================================
CREATE TABLE agency.tourists (
    id         INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    name       VARCHAR(255) NOT NULL,
    secondname VARCHAR(255) NOT NULL,
    patronymic VARCHAR(255),
    size       SMALLINT CHECK (size > 0)
);

-- ============================================================
-- 3. Снаряжение
-- ============================================================
CREATE TABLE agency.equipments (
    id             int PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    type           VARCHAR(255) NOT NULL,
    size           SMALLINT CHECK (size > 0),
    damage_procent SMALLINT DEFAULT 100,
    CONSTRAINT chk_damage_procent CHECK (damage_procent >= 0 AND damage_procent <= 100)
);

-- ============================================================
-- 4. Инспекторы
-- ============================================================
CREATE TABLE agency.inspectors (
    id              int PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    specialization  varchar(255) NOT NULL,
    expiration_date date,
    fcs             varchar(255)
);

-- ============================================================
-- 5. Туры
-- ============================================================
CREATE TABLE agency.tours (
    id           int PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    inspector_id int NOT NULL,
    tour_name    varchar(255) NOT NULL,
    difficult    SMALLINT NOT NULL,
    start_time   timestamp NOT NULL DEFAULT now(),
    CONSTRAINT fk_inspector FOREIGN KEY (inspector_id) REFERENCES agency.inspectors(id) ON DELETE RESTRICT,
    CONSTRAINT fk_type FOREIGN KEY (tour_name, difficult) REFERENCES agency.tour_types(name, difficult) ON DELETE CASCADE
);

-- ============================================================
-- 6. Билеты (турист — тур)
-- ============================================================
CREATE TABLE agency.tickets (
    id_tourist int NOT NULL,
    id_tour    int NOT NULL,
    CONSTRAINT pk_ticket PRIMARY KEY (id_tourist, id_tour),
    CONSTRAINT fk_ticket_tourist FOREIGN KEY (id_tourist) REFERENCES agency.tourists (id) ON DELETE CASCADE,
    CONSTRAINT fk_ticket_tour    FOREIGN KEY (id_tour)    REFERENCES agency.tours (id)    ON DELETE RESTRICT
);

-- ============================================================
-- 7. Акты передачи снаряжения
-- ============================================================
CREATE TABLE agency.shering_acts (
    id_tour      int NOT NULL,
    id_equipment int NOT NULL,
    CONSTRAINT pk_shering          PRIMARY KEY (id_tour, id_equipment),
    CONSTRAINT fk_shering_tour     FOREIGN KEY (id_tour)      REFERENCES agency.tours (id)       ON DELETE CASCADE,
    CONSTRAINT fk_shering_equipment FOREIGN KEY (id_equipment) REFERENCES agency.equipments (id)  ON DELETE CASCADE
);

-- ============================================================
-- 8. Типы документов для тура
-- ============================================================
CREATE TABLE agency.doc_types (
    tour      varchar(255) NOT NULL,
    doc       varchar(511) NOT NULL,
    difficult SMALLINT,
    CONSTRAINT pk_doc_type  PRIMARY KEY (tour, doc),
    CONSTRAINT fk_tour_doc_type FOREIGN KEY (tour, difficult) REFERENCES agency.tour_types (name, difficult) ON DELETE CASCADE
);

-- ============================================================
-- 9. Документы туристов
-- ============================================================
CREATE TABLE agency.doc (
    doc_type        varchar(511) NOT NULL,
    num             bigint NOT NULL,
    id_tourist      int NOT NULL,
    expiration_date date,
    CONSTRAINT pk_doc      PRIMARY KEY (doc_type, num),
    CONSTRAINT fk_tourist  FOREIGN KEY (id_tourist) REFERENCES agency.tourists (id) ON DELETE CASCADE
);
