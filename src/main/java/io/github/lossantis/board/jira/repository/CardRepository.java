package io.github.lossantis.board.jira.repository;

import io.github.lossantis.board.jira.model.Card;

import java.sql.SQLException;
import java.util.Optional;

public interface CardRepository {
    Long save(Card card) throws SQLException;
    void update(Card card) throws SQLException;
    Optional<Card> findById(Long id) throws SQLException;
}