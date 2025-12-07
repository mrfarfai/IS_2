-- Миграция V1: Инициализация базы данных для Product Management System
-- Выполняется автоматически при первом запуске приложения

-- Создание последовательностей для генерации ID
CREATE SEQUENCE IF NOT EXISTS product_id_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS organization_id_seq START WITH 1 INCREMENT BY 1;

-- Таблица организаций
CREATE TABLE IF NOT EXISTS organizations (
    id INTEGER PRIMARY KEY DEFAULT nextval('organization_id_seq'),
    name VARCHAR(255) NOT NULL,
    annual_turnover INTEGER NOT NULL CHECK (annual_turnover > 0),
    employees_count INTEGER NOT NULL CHECK (employees_count > 0),
    rating REAL NOT NULL CHECK (rating > 0),
    type VARCHAR(50),
    -- Официальный адрес
    official_street VARCHAR(255),
    official_town_x INTEGER,
    official_town_y BIGINT,
    official_town_name VARCHAR(832),
    -- Почтовый адрес (обязателен)
    postal_street VARCHAR(255),
    postal_town_x INTEGER NOT NULL,
    postal_town_y BIGINT NOT NULL,
    postal_town_name VARCHAR(832) NOT NULL
);

-- Таблица продуктов
CREATE TABLE IF NOT EXISTS products (
    id BIGINT PRIMARY KEY DEFAULT nextval('product_id_seq'),
    name VARCHAR(255) NOT NULL,
    coordinates_x INTEGER NOT NULL,
    coordinates_y DOUBLE PRECISION NOT NULL CHECK (coordinates_y > -30),
    creation_date DATE NOT NULL,
    unit_of_measure VARCHAR(50) NOT NULL,
    manufacturer_id INTEGER NOT NULL,
    price DOUBLE PRECISION NOT NULL CHECK (price > 0),
    manufacture_cost INTEGER DEFAULT 0,
    rating DOUBLE PRECISION NOT NULL CHECK (rating > 0),
    part_number VARCHAR(255),
    -- Владелец (опционально)
    owner_name VARCHAR(255),
    owner_eye_color VARCHAR(50),
    owner_hair_color VARCHAR(50),
    owner_weight DOUBLE PRECISION,
    owner_nationality VARCHAR(50),
    owner_location_x INTEGER,
    owner_location_y BIGINT,
    owner_location_name VARCHAR(832),
    FOREIGN KEY (manufacturer_id) REFERENCES organizations(id) ON DELETE CASCADE
);

-- Создание индексов для улучшения производительности
CREATE INDEX IF NOT EXISTS idx_products_manufacturer ON products(manufacturer_id);
CREATE INDEX IF NOT EXISTS idx_products_name ON products(name);
CREATE INDEX IF NOT EXISTS idx_products_price ON products(price);
CREATE INDEX IF NOT EXISTS idx_products_rating ON products(rating);
CREATE INDEX IF NOT EXISTS idx_organizations_name ON organizations(name);

-- Комментарии к таблицам
COMMENT ON TABLE organizations IS 'Таблица организаций-производителей';
COMMENT ON TABLE products IS 'Таблица продуктов';

