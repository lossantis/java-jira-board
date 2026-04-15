package io.github.lossantis.board.jira.service;

import io.github.lossantis.board.jira.exception.NotFoundException;
import io.github.lossantis.board.jira.model.Card;
import io.github.lossantis.board.jira.repository.BoardRepository;
import io.github.lossantis.board.jira.repository.CardBlockRepository;
import io.github.lossantis.board.jira.repository.CardRepository;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.time.LocalDateTime;

@AllArgsConstructor
public class CardService {

    private static final Logger log = LoggerFactory.getLogger(CardService.class);

    private final CardRepository cardRepository;
    private final BoardRepository boardRepository;
    private final CardBlockRepository cardBlockRepository;
    private final Connection connection;

    public Long createCard(Long boardId, String title, String description) throws Exception {
        var board = boardRepository.findById(boardId)
                .orElseThrow(() -> new NotFoundException("Board not found"));

        var initialColumn = board.getInitialColumn();

        Card card = new Card(
                null,
                title,
                description,
                LocalDateTime.now(),
                initialColumn.getId(),
                false
        );

        try {
            Long cardId = cardRepository.save(card);
            connection.commit();
            log.info("Card created with id={}", cardId);
            return cardId;
        } catch (Exception e) {
            connection.rollback();
            throw e;
        }
    }

    public void moveToNextColumn(Long boardId, Long cardId) throws Exception {
        var board = boardRepository.findById(boardId)
                .orElseThrow(() -> new NotFoundException("Board not found"));

        var card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));

        card.moveToNext(board);

        try {
            cardRepository.update(card);
            connection.commit();
            log.info("Card {} moved", cardId);
        } catch (Exception e) {
            connection.rollback();
            throw e;
        }
    }

    public void cancelCard(Long boardId, Long cardId) throws Exception {
        var board = boardRepository.findById(boardId)
                .orElseThrow(() -> new NotFoundException("Board not found"));

        var card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));

        card.cancel(board);

        try {
            cardRepository.update(card);
            connection.commit();
            log.info("Card {} cancelled", cardId);
        } catch (Exception e) {
            connection.rollback();
            throw e;
        }
    }

    public void blockCard(Long boardId, Long cardId, String reason) throws Exception {
        var board = boardRepository.findById(boardId)
                .orElseThrow(() -> new NotFoundException("Board not found"));

        var card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));

        var currentColumn = board.findColumnById(card.getBoardColumnId());
        card.block(currentColumn);

        try {
            cardRepository.update(card);
            cardBlockRepository.createBlock(cardId, reason);
            connection.commit();
            log.info("Card {} blocked", cardId);
        } catch (Exception e) {
            connection.rollback();
            throw e;
        }
    }

    public void unblockCard(Long cardId, String reason) throws Exception {
        var card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));

        card.unblock();

        try {
            cardRepository.update(card);
            cardBlockRepository.finishBlock(cardId, reason);
            connection.commit();
            log.info("Card {} unblocked", cardId);
        } catch (Exception e) {
            connection.rollback();
            throw e;
        }
    }

    public Card findById(Long cardId) throws Exception {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));
    }
}