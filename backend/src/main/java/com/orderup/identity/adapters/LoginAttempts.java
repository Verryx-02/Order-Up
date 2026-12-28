package com.orderup.identity.adapters;

import java.util.concurrent.TimeUnit;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Counts the login attempts of every email, also of emails that are not registered. After 5 wrong passwords, the email has to wait. */
@Component
class LoginAttempts {

    private final JdbcClient database;
    private final EmailLookup emailLookup;

    LoginAttempts(JdbcClient database, EmailLookup emailLookup) {
        this.database = database;
        this.emailLookup = emailLookup;
    }

    /**
     * Counts this attempt, before the password is checked. False means: this email has to wait, and nothing is counted.
     * With "read, add 1, save" in Java, two attempts at the same moment could both read 3
     * and both increase the count and save 4, so one of them would not be counted.
     * When using one SQL statement, the database locks the row: the second attempt waits for the first, reads 4 and saves 5.
     */
    boolean count(String email) {
        return database.sql("""
                INSERT INTO login_attempts AS saved (email_lookup, attempts, last_attempt_at)
                VALUES (:emailLookup, 1, now())
                ON CONFLICT (email_lookup) DO UPDATE
                SET attempts = saved.attempts + 1,
                    last_attempt_at = now(),
                    wait_until = CASE
                        WHEN saved.attempts + 1 < 5 THEN NULL -- the first 4 attempts: no wait
                        WHEN saved.attempts + 1 = 5 THEN now() + INTERVAL '1 minute'
                        WHEN saved.attempts + 1 = 6 THEN now() + INTERVAL '2 minutes'
                        WHEN saved.attempts + 1 = 7 THEN now() + INTERVAL '4 minutes'
                        WHEN saved.attempts + 1 = 8 THEN now() + INTERVAL '8 minutes'
                        ELSE now() + INTERVAL '15 minutes'
                    END
                WHERE saved.wait_until IS NULL OR saved.wait_until <= now()
                """)
                .param("emailLookup", emailLookup.hash(email)) // kh
                .update() == 1;
    }

    /** After a right password, we delete the row. Without a row, the email starts at zero again. */
    void reset(String email) {
        database.sql("DELETE FROM login_attempts WHERE email_lookup = :emailLookup")
                .param("emailLookup", emailLookup.hash(email))
                .update();
    }

    /** When the login failed for another reason, for example a database error, the attempt does not count. */
    void takeBack(String email) {
        database.sql("""
                UPDATE login_attempts SET attempts = attempts - 1, wait_until = NULL
                WHERE email_lookup = :emailLookup
                """)
                .param("emailLookup", emailLookup.hash(email))
                .update();
    }

    /**
     * Every hour, deletes the counts of emails whose last login attempt was more than 24 hours ago.
     * Without this, the table would keep growing, because everybody can type invented emails.
     * Every copy of the backend does this. It does no harm: the second one finds nothing left to delete.
     */
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.HOURS)
    void deleteOldRows() {
        database.sql("DELETE FROM login_attempts WHERE last_attempt_at < now() - INTERVAL '24 hours'").update();
    }
}