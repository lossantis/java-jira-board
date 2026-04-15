package io.github.lossantis.board.jira.infrastructure.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionFactory {

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("BOARD_DB_URL", "jdbc:mysql://localhost:13306/board");
        String user = System.getenv().getOrDefault("BOARD_DB_USER", "board");
        String password = System.getenv().getOrDefault("BOARD_DB_PASSWORD", "board");

        Connection connection = DriverManager.getConnection(url, user, password);
        connection.setAutoCommit(false);

        return connection;
    }
}