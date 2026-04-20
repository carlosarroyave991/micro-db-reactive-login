-- =============================================================================
-- Esquema security — alineado con las entidades R2DBC (*Entity.java)
-- Motor: PostgreSQL
--
-- Tipos Java → PostgreSQL (R2DBC / Spring Data Relational):
--   Long                  → BIGINT
--   String                → VARCHAR(n)
--   Boolean               → BOOLEAN
--   java.time.OffsetDateTime → TIMESTAMP WITH TIME ZONE  (alias: TIMESTAMPTZ)
--       Los instantes se guardan en UTC internamente; al leer, R2DBC devuelve
--       OffsetDateTime con el offset correcto (ISO-8601).
-- =============================================================================

CREATE SCHEMA IF NOT EXISTS security;

-- -----------------------------------------------------------------------------
-- RoleEntity  @Table(name = "role", schema = "security")
--   Long id          → id
--   String name      → name
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS security.role (
    id   BIGSERIAL    PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- -----------------------------------------------------------------------------
-- UserEntity  @Table(name = "users", schema = "security")
--   Long id                        → id
--   String email, password, ...    → mismos nombres (snake solo donde @Column)
--   @Column("is_active") Boolean   → is_active
--   @Column("created_at") OffsetDateTime → created_at  TIMESTAMPTZ
--   @Column("last_login") OffsetDateTime → last_login  TIMESTAMPTZ NULL (opcional)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS security.users (
    id         BIGSERIAL     PRIMARY KEY,
    email      VARCHAR(255)  NOT NULL UNIQUE,
    password   VARCHAR(255)  NOT NULL,
    name       VARCHAR(100)  NOT NULL,
    lastname   VARCHAR(100)  NOT NULL,
    phone      VARCHAR(20)   NOT NULL,
    dni        VARCHAR(10)   NOT NULL,
    is_active  BOOLEAN       NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    last_login TIMESTAMP WITH TIME ZONE
);

-- -----------------------------------------------------------------------------
-- UserRoleEntity  @Table(name = "user_role", schema = "security")
--   @Column("user_id") Long  → user_id  FK → users.id
--   @Column("role_id") Long   → role_id  FK → role.id
--   Clave primaria compuesta (la entidad no define @Id; el repositorio inserta par)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS security.user_role (
    user_id BIGINT NOT NULL REFERENCES security.users (id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES security.role (id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- -----------------------------------------------------------------------------
-- RefreshTokenEntity  @Table(name = "refresh_token", schema = "security")
--   Long id
--   @Column("user_id") Long
--   @Column("token_hash") String
--   @Column("expires_at") OffsetDateTime → expires_at  TIMESTAMPTZ NOT NULL
--   Boolean revoked
--   @Column("created_at") OffsetDateTime → created_at  TIMESTAMPTZ NOT NULL
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS security.refresh_token (
    id         BIGSERIAL     PRIMARY KEY,
    user_id    BIGINT        NOT NULL REFERENCES security.users (id) ON DELETE CASCADE,
    token_hash VARCHAR(255)  NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked    BOOLEAN       NOT NULL DEFAULT false,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_refresh_token_user ON security.refresh_token (user_id);

-- =============================================================================
-- Datos semilla
-- =============================================================================

INSERT INTO security.role (name)
VALUES
    ('admin'),
    ('user')
ON CONFLICT (name) DO NOTHING;

INSERT INTO security.users (email, password, name, lastname, phone, dni, is_active, created_at)
VALUES (
    'admin@mail.com',
    '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.7u41W3u', -- admin123
    'Admin',
    'System',
    '123456789',
    '10203040',
    true,
    NOW()
)
ON CONFLICT (email) DO NOTHING;

INSERT INTO security.user_role (user_id, role_id)
SELECT u.id, r.id
FROM security.users u
JOIN security.role r ON r.name = 'admin'
WHERE u.email = 'admin@mail.com'
ON CONFLICT (user_id, role_id) DO NOTHING;
