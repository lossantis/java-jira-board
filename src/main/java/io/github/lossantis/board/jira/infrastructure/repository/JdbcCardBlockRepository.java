package io.github.lossantis.board.jira.infrastructure.repository;

import io.github.lossantis.board.jira.model.CardBlock;
import io.github.lossantis.board.jira.repository.CardBlockRepository;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
public class JdbcCardBlockRepository implements CardBlockRepository {

    private final Connection connection;

    @Override
    public void createBlock(Long cardId, String reason) throws java.sql.SQLException {
        String sql = """
                insert into card_blocks(card_id, block_reason, blocked_at)
                values (?, ?, current_timestamp)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cardId);
            ps.setString(2, reason);
            ps.executeUpdate();
        }
    }

    @Override
    public void finishBlock(Long cardId, String reason) throws java.sql.SQLException {
        String sql = """
                update card_blocks
                   set unblock_reason = ?, unblocked_at = current_timestamp
                 where card_id = ?
                   and unblocked_at is null
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, reason);
            ps.setLong(2, cardId);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No active block found for card");
            }
        }
    }

    @Override
    public List<CardBlock> findByCardId(Long cardId) throws java.sql.SQLException {
        String sql = """
                select id, card_id, block_reason, unblock_reason, blocked_at, unblocked_at
                  from card_blocks
                 where card_id = ?
                 order by blocked_at
                """;

        var list = new ArrayList<CardBlock>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cardId);

            try (var rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new CardBlock(
                            rs.getLong("id"),
                            rs.getLong("card_id"),
                            rs.getString("block_reason"),
                            rs.getString("unblock_reason"),
                            rs.getTimestamp("blocked_at").toLocalDateTime(),
                            rs.getTimestamp("unblocked_at") == null ? null : rs.getTimestamp("unblocked_at").toLocalDateTime()
                    ));
                }
            }
        }

        return list;
    }
}
