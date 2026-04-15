package io.github.lossantis.board.jira;

import io.github.lossantis.board.jira.controller.BoardController;
import io.github.lossantis.board.jira.controller.CardController;
import io.github.lossantis.board.jira.infrastructure.config.ConnectionFactory;
import io.github.lossantis.board.jira.infrastructure.migration.MigrationStrategy;
import io.github.lossantis.board.jira.infrastructure.repository.JdbcBoardRepository;
import io.github.lossantis.board.jira.infrastructure.repository.JdbcCardBlockRepository;
import io.github.lossantis.board.jira.infrastructure.repository.JdbcCardRepository;
import io.github.lossantis.board.jira.service.BoardService;
import io.github.lossantis.board.jira.service.CardService;
import io.github.lossantis.board.jira.view.MainMenu;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("Starting application");

        try (Connection migrationConnection = ConnectionFactory.getConnection()) {
            new MigrationStrategy(migrationConnection).executeMigration();
            migrationConnection.commit();
            log.info("Database migration finished");
        } catch (Exception e) {
            log.error("Error running migrations", e);
            return;
        }

        try (Connection connection = ConnectionFactory.getConnection()) {
            var boardRepository = new JdbcBoardRepository(connection);
            var cardRepository = new JdbcCardRepository(connection);
            var cardBlockRepository = new JdbcCardBlockRepository(connection);

            var boardService = new BoardService(boardRepository, connection);
            var cardService = new CardService(cardRepository, boardRepository, cardBlockRepository, connection);

            var boardController = new BoardController(boardService);
            var cardController = new CardController(cardService);

            new MainMenu(boardController, cardController).execute();
        } catch (Exception e) {
            log.error("Unexpected application error", e);
        }
    }
}