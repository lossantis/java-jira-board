package io.github.lossantis.board.jira.repository;

import io.github.lossantis.board.jira.model.CardBlock;

import java.sql.SQLException;
import java.util.List;

public interface CardBlockRepository {
    void createBlock(Long cardId, String reason) throws SQLException;
    void finishBlock(Long cardId, String reason) throws SQLException;
    List<CardBlock> findByCardId(Long cardId) throws SQLException;
}