package io.github.lossantis.board.jira.controller;

import io.github.lossantis.board.jira.model.Card;
import io.github.lossantis.board.jira.service.CardService;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class CardController {

    private final CardService cardService;

    public Long createCard(Long boardId, String title, String description) throws Exception {
        return cardService.createCard(boardId, title, description);
    }

    public void moveToNextColumn(Long boardId, Long cardId) throws Exception {
        cardService.moveToNextColumn(boardId, cardId);
    }

    public void cancelCard(Long boardId, Long cardId) throws Exception {
        cardService.cancelCard(boardId, cardId);
    }

    public void blockCard(Long boardId, Long cardId, String reason) throws Exception {
        cardService.blockCard(boardId, cardId, reason);
    }

    public void unblockCard(Long boardId, Long cardId, String reason) throws Exception {
        cardService.unblockCard(boardId, cardId, reason);
    }

    public Card getCard(Long boardId, Long cardId) throws Exception {
        return cardService.findById(boardId, cardId);
    }
}
