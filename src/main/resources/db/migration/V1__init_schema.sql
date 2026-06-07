-- =====================================================
--  FinTrack — Migración inicial
--  Todas las tablas, índices y datos semilla
-- =====================================================

-- Extensión para generar UUIDs nativamente en PostgreSQL
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ─────────────────────────────────────────────────────
--  USERS
-- ─────────────────────────────────────────────────────
CREATE TABLE users (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    first_name       VARCHAR(100)        NOT NULL,
    last_name        VARCHAR(100)        NOT NULL,
    email            VARCHAR(255)        NOT NULL UNIQUE,
    password_hash    VARCHAR(255)        NOT NULL,
    preferred_currency VARCHAR(3)        NOT NULL DEFAULT 'PEN',
    status           VARCHAR(20)         NOT NULL DEFAULT 'ACTIVE',
    created_at       TIMESTAMP           NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP           NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_users_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED')),
    CONSTRAINT chk_users_currency CHECK (char_length(preferred_currency) = 3)
);

-- ─────────────────────────────────────────────────────
--  REFRESH TOKENS
-- ─────────────────────────────────────────────────────
CREATE TABLE refresh_tokens (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      UUID         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash   VARCHAR(255) NOT NULL UNIQUE,
    expires_at   TIMESTAMP    NOT NULL,
    created_at   TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ─────────────────────────────────────────────────────
--  PASSWORD RESET TOKENS
-- ─────────────────────────────────────────────────────
CREATE TABLE password_reset_tokens (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      UUID         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash   VARCHAR(255) NOT NULL UNIQUE,
    expires_at   TIMESTAMP    NOT NULL,
    used         BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ─────────────────────────────────────────────────────
--  CATEGORIES
--  user_id NULL = global (disponible para todos)
--  user_id NOT NULL = personalizada del usuario
-- ─────────────────────────────────────────────────────
CREATE TABLE categories (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID         REFERENCES users(id) ON DELETE CASCADE,
    name        VARCHAR(100) NOT NULL,
    icon        VARCHAR(50)  NOT NULL DEFAULT 'tag',
    color       VARCHAR(7)   NOT NULL DEFAULT '#6366f1',
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_categories_color CHECK (color ~ '^#[0-9A-Fa-f]{6}$')
);

-- ─────────────────────────────────────────────────────
--  PAYMENT METHODS
--  Mismo patrón dual: global y personalizado
-- ─────────────────────────────────────────────────────
CREATE TABLE payment_methods (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID         REFERENCES users(id) ON DELETE CASCADE,
    name        VARCHAR(100) NOT NULL,
    type        VARCHAR(30)  NOT NULL DEFAULT 'OTHER',
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_payment_methods_type CHECK (
        type IN ('CASH','DEBIT_CARD','CREDIT_CARD','TRANSFER','YAPE','PLIN','OTHER')
    )
);

-- ─────────────────────────────────────────────────────
--  EXPENSES
-- ─────────────────────────────────────────────────────
CREATE TABLE expenses (
    id                  UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID           NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id         UUID           NOT NULL REFERENCES categories(id),
    payment_method_id   UUID           NOT NULL REFERENCES payment_methods(id),
    amount              DECIMAL(12, 2) NOT NULL,
    currency            VARCHAR(3)     NOT NULL DEFAULT 'PEN',
    expense_date        DATE           NOT NULL,
    description         VARCHAR(500)   NOT NULL,
    notes               TEXT,
    receipt_url         VARCHAR(500),
    created_at          TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP      NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_expenses_amount CHECK (amount > 0)
);

-- ─────────────────────────────────────────────────────
--  INCOMES
-- ─────────────────────────────────────────────────────
CREATE TABLE incomes (
    id            UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id       UUID           NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    amount        DECIMAL(12, 2) NOT NULL,
    currency      VARCHAR(3)     NOT NULL DEFAULT 'PEN',
    source_type   VARCHAR(30)    NOT NULL DEFAULT 'OTHER',
    income_date   DATE           NOT NULL,
    description   VARCHAR(500)   NOT NULL,
    created_at    TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP      NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_incomes_amount CHECK (amount > 0),
    CONSTRAINT chk_incomes_source CHECK (
        source_type IN ('SALARY','FREELANCE','INVESTMENT','BUSINESS','GIFT','OTHER')
    )
);

-- ─────────────────────────────────────────────────────
--  BUDGETS
-- ─────────────────────────────────────────────────────
CREATE TABLE budgets (
    id             UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id        UUID           NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id    UUID           REFERENCES categories(id),
    limit_amount   DECIMAL(12, 2) NOT NULL,
    currency       VARCHAR(3)     NOT NULL DEFAULT 'PEN',
    month          INTEGER        NOT NULL,
    year           INTEGER        NOT NULL,
    alert_sent     BOOLEAN        NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP      NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_budgets_amount   CHECK (limit_amount > 0),
    CONSTRAINT chk_budgets_month    CHECK (month BETWEEN 1 AND 12),
    CONSTRAINT chk_budgets_year     CHECK (year > 2000),
    CONSTRAINT uq_budgets           UNIQUE (user_id, category_id, month, year)
);

-- ─────────────────────────────────────────────────────
--  SAVING GOALS
-- ─────────────────────────────────────────────────────
CREATE TABLE saving_goals (
    id               UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id          UUID           NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name             VARCHAR(200)   NOT NULL,
    target_amount    DECIMAL(12, 2) NOT NULL,
    current_amount   DECIMAL(12, 2) NOT NULL DEFAULT 0,
    currency         VARCHAR(3)     NOT NULL DEFAULT 'PEN',
    target_date      DATE,
    status           VARCHAR(20)    NOT NULL DEFAULT 'IN_PROGRESS',
    created_at       TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP      NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_saving_goals_target  CHECK (target_amount > 0),
    CONSTRAINT chk_saving_goals_current CHECK (current_amount >= 0),
    CONSTRAINT chk_saving_goals_status  CHECK (status IN ('IN_PROGRESS','COMPLETED','CANCELLED'))
);

-- ─────────────────────────────────────────────────────
--  AUDIT LOGS
-- ─────────────────────────────────────────────────────
CREATE TABLE audit_logs (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID         REFERENCES users(id) ON DELETE SET NULL,
    action      VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50),
    entity_id   UUID,
    ip_address  VARCHAR(45),
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- =====================================================
--  ÍNDICES
-- =====================================================

-- Users
CREATE UNIQUE INDEX idx_users_email ON users(email);

-- Refresh tokens
CREATE INDEX idx_refresh_tokens_user    ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_expires ON refresh_tokens(expires_at);

-- Categories
CREATE INDEX idx_categories_user     ON categories(user_id) WHERE user_id IS NOT NULL;
CREATE INDEX idx_categories_global   ON categories(is_active) WHERE user_id IS NULL;

-- Payment methods
CREATE INDEX idx_payment_methods_user ON payment_methods(user_id) WHERE user_id IS NOT NULL;

-- Expenses — los más consultados
CREATE INDEX idx_expenses_user_date     ON expenses(user_id, expense_date DESC);
CREATE INDEX idx_expenses_user_category ON expenses(user_id, category_id, expense_date);
CREATE INDEX idx_expenses_user_payment  ON expenses(user_id, payment_method_id);

-- Incomes
CREATE INDEX idx_incomes_user_date ON incomes(user_id, income_date DESC);

-- Budgets
CREATE INDEX idx_budgets_user_period ON budgets(user_id, month, year);

-- Audit logs
CREATE INDEX idx_audit_logs_user ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_date ON audit_logs(created_at DESC);

-- =====================================================
--  DATOS SEMILLA — Categorías globales
-- =====================================================
INSERT INTO categories (id, user_id, name, icon, color) VALUES
    (gen_random_uuid(), NULL, 'Alimentación',    'shopping-cart',  '#ef4444'),
    (gen_random_uuid(), NULL, 'Transporte',       'car',            '#f97316'),
    (gen_random_uuid(), NULL, 'Salud',            'heart',          '#ec4899'),
    (gen_random_uuid(), NULL, 'Educación',        'book',           '#8b5cf6'),
    (gen_random_uuid(), NULL, 'Tecnología',       'device-laptop',  '#3b82f6'),
    (gen_random_uuid(), NULL, 'Entretenimiento',  'device-tv',      '#06b6d4'),
    (gen_random_uuid(), NULL, 'Servicios',        'file-invoice',   '#14b8a6'),
    (gen_random_uuid(), NULL, 'Hogar',            'home',           '#84cc16'),
    (gen_random_uuid(), NULL, 'Ropa',             'hanger',         '#f59e0b'),
    (gen_random_uuid(), NULL, 'Otros',            'dots-circle',    '#6b7280');

-- =====================================================
--  DATOS SEMILLA — Métodos de pago globales
-- =====================================================
INSERT INTO payment_methods (id, user_id, name, type) VALUES
    (gen_random_uuid(), NULL, 'Efectivo',        'CASH'),
    (gen_random_uuid(), NULL, 'Tarjeta débito',  'DEBIT_CARD'),
    (gen_random_uuid(), NULL, 'Tarjeta crédito', 'CREDIT_CARD'),
    (gen_random_uuid(), NULL, 'Transferencia',   'TRANSFER'),
    (gen_random_uuid(), NULL, 'Yape',            'YAPE'),
    (gen_random_uuid(), NULL, 'Plin',            'PLIN');