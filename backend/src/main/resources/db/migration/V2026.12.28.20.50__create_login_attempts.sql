-- Counts the wrong passwords in a row, so that nobody can try passwords forever.
-- It has its own table, because we also count emails that are not registered.
CREATE TABLE login_attempts (
    email_lookup    VARCHAR(64)              PRIMARY KEY, -- kh, see TDR 0020: one row for each email
    attempts        INTEGER                  NOT NULL,    -- how many since the last right password
    wait_until      TIMESTAMP WITH TIME ZONE,             -- empty: this email does not have to wait
    last_attempt_at TIMESTAMP WITH TIME ZONE NOT NULL     -- to delete old rows
);