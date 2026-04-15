package io.github.lossantis.board.jira.infrastructure.repository;

import io.github.lossantis.board.jira.model.Card;
import io.github.lossantis.board.jira.repository.CardRepository;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

@AllArgsConstructor
public class JdbcCardRepository implements CardRepository {

    private final Connection connection;

    @Override
    public Long save(Card card) throws java.sql.SQLException {
        String sql = """
                insert into cards(title, description, created_at, board_column_id, blocked)
                values (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, card.getTitle());
            ps.setString(2, card.getDescription());
            ps.setTimestamp(3, java.sql.Timestamp.valueOf(card.getCreatedAt()));
            ps.setLong(4, card.getBoardColumnId());
            ps.setBoolean(5, card.isBlocked());
            ps.executeUpdate();

            try (var keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Card id was not generated");
                }
                return keys.getLong(1);
            }
        }
    }

    @Override
    public void update(Card card) throws java.sql.SQLException {
        String sql = """
                update cards
                   set title = ?, description = ?, created_at = ?, board_column_id = ?, blocked = ?
                 where id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, card.getTitle());
            ps.setString(2, card.getDescription());
            ps.setTimestamp(3, java.sql.Timestamp.valueOf(card.getCreatedAt()));
            ps.setLong(4, card.getBoardColumnId());
            ps.setBoolean(5, card.isBlocked());
            ps.setLong(6, card.getId());

            if (ps.executeUpdate() == 0) {
                throw new SQLException("Card not found for update");
            }
        }
    }

    @Override
    public Optional<Card> findById(Long id) throws java.sql.SQLException {
        String sql = """
                select id, title, description, created_at, board_column_id, blocked
                  from cards
                 where id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);

            try (var rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }

                return Optional.of(new Card(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getLong("board_column_id"),
                        rs.getBoolean("blocked")
                ));
            }
        }
    }
}
