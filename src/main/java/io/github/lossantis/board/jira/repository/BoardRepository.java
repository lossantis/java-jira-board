package io.github.lossantis.board.jira.repository;

import io.github.lossantis.board.jira.model.Board;

import java.sql.SQLException;
import java.util.Optional;

public interface BoardRepository {
    Long save(Board board) throws SQLException;
    Optional<Board> findById(Long id) throws SQLException;
    boolean delete(Long id) throws SQLException;
}