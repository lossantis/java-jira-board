package io.github.lossantis.board.jira.infrastructure.repository;

import io.github.lossantis.board.jira.model.Board;
import io.github.lossantis.board.jira.model.BoardColumn;
import io.github.lossantis.board.jira.model.ColumnKind;
import io.github.lossantis.board.jira.repository.BoardRepository;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Optional;

@AllArgsConstructor
public class JdbcBoardRepository implements BoardRepository {

    private final Connection connection;

    @Override
    public Long save(Board board) throws java.sql.SQLException {
        String boardSql = "insert into boards(name) values (?)";

        try (PreparedStatement ps = connection.prepareStatement(boardSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, board.getName());
            ps.executeUpdate();

            try (var keys = ps.getGeneratedKeys()) {
                keys.next();
                long boardId = keys.getLong(1);

                String columnSql = "insert into board_columns(board_id, name, position, kind) values (?, ?, ?, ?)";

                try (PreparedStatement cps = connection.prepareStatement(columnSql)) {
                    for (BoardColumn column : board.getColumns()) {
                        cps.setLong(1, boardId);
                        cps.setString(2, column.getName());
                        cps.setInt(3, column.getPosition());
                        cps.setString(4, column.getKind().name());
                        cps.addBatch();
                    }
                    cps.executeBatch();
                }

                return boardId;
            }
        }
    }

    @Override
    public Optional<Board> findById(Long id) throws java.sql.SQLException {
        String boardSql = "select id, name from boards where id = ?";
        String columnsSql = "select id, name, position, kind from board_columns where board_id = ? order by position";

        try (PreparedStatement ps = connection.prepareStatement(boardSql)) {
            ps.setLong(1, id);

            try (var rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }

                String name = rs.getString("name");
                var columns = new ArrayList<BoardColumn>();

                try (PreparedStatement cps = connection.prepareStatement(columnsSql)) {
                    cps.setLong(1, id);

                    try (var crs = cps.executeQuery()) {
                        while (crs.next()) {
                            columns.add(new BoardColumn(
                                    crs.getLong("id"),
                                    crs.getString("name"),
                                    crs.getInt("position"),
                                    ColumnKind.valueOf(crs.getString("kind"))
                            ));
                        }
                    }
                }

                return Optional.of(new Board(id, name, columns));
            }
        }
    }

    @Override
    public boolean delete(Long id) throws java.sql.SQLException {
        String sql = "delete from boards where id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}