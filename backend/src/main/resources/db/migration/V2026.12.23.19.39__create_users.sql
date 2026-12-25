-- Users log in with their email. Because an email can change, other tables must remember the user by id, not by email.
CREATE TABLE users (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email         VARCHAR(100) NOT NULL UNIQUE CHECK (email = lower(email)),
    password_hash VARCHAR(255) NOT NULL
);

-- One row for each role of a user, so a user can have several roles.
CREATE TABLE user_roles (
    user_id BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    role    VARCHAR(20) NOT NULL CHECK (role IN ('CUSTOMER', 'MANAGER', 'KITCHEN', 'COLLECTION')),
    PRIMARY KEY (user_id, role)
);