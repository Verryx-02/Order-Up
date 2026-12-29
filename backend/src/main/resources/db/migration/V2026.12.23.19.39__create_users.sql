-- Users log in with their email. Because an email can change, other tables must remember the user by id, not by email.
-- The email itself is never saved, only encrypted. The letters are explained in TDR 0020.
CREATE TABLE users (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email_lookup     VARCHAR(64)   NOT NULL UNIQUE, -- kh: finds the user, and nobody can register twice
    email_salt       VARCHAR(32)   NOT NULL,        -- s
    email_nonce      VARCHAR(24)   NOT NULL,        -- n
    email_ciphertext VARCHAR(1000) NOT NULL,        -- c: the encrypted email
    password_hash    VARCHAR(255)  NOT NULL         -- h, with its salt (sp) and the Argon2id settings
);

-- One row for each role of a user, so a user can have several roles.
CREATE TABLE user_roles (
    user_id BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    role    VARCHAR(20) NOT NULL CHECK (role IN ('CUSTOMER', 'MANAGER', 'KITCHEN', 'COLLECTION')),
    PRIMARY KEY (user_id, role)
);