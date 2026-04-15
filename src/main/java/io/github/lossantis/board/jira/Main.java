package io.github.lossantis.board.jira;

import io.github.lossantis.board.jira.infrastructure.config.ConnectionFactory;
import io.github.lossantis.board.jira.infrastructure.migration.MigrationStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("Starting application...");

        try (Connection migrationConnection = ConnectionFactory.getConnection()) {
            new MigrationStrategy(migrationConnection).executeMigration();
            migrationConnection.commit();
            log.info("Database migration finished");
        } catch (Exception e) {
            log.error("Error running migrations", e);
            return;
        }
    }
}
