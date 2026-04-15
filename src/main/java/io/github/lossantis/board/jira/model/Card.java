package io.github.lossantis.board.jira.model;

import io.github.lossantis.board.jira.exception.DomainException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class Card {

    private Long id;
    private String title;
    private String description;
    private LocalDateTime createdAt;
    private Long boardColumnId;
    private boolean blocked;

    public void block(BoardColumn currentColumn) {
        if (blocked) {
            throw new DomainException("Card is already blocked");
        }

        if (currentColumn.isFinalColumn() || currentColumn.isCancelColumn()) {
            throw new DomainException("Card in FINAL or CANCEL column cannot be blocked");
        }

        this.blocked = true;
    }

    public void unblock() {
        if (!blocked) {
            throw new DomainException("Card is not blocked");
        }

        this.blocked = false;
    }

    public void moveToNext(Board board) {
        if (blocked) {
            throw new DomainException("Blocked card cannot be moved");
        }

        BoardColumn currentColumn = board.findColumnById(boardColumnId);

        if (currentColumn.isFinalColumn()) {
            throw new DomainException("Card is already in final column");
        }

        if (currentColumn.isCancelColumn()) {
            throw new DomainException("Cancelled card cannot move");
        }

        BoardColumn nextColumn = board.nextColumnOf(boardColumnId);
        this.boardColumnId = nextColumn.getId();
    }

    public void cancel(Board board) {
        if (blocked) {
            throw new DomainException("Blocked card cannot be cancelled");
        }

        BoardColumn currentColumn = board.findColumnById(boardColumnId);

        if (currentColumn.isFinalColumn()) {
            throw new DomainException("Card in final column cannot be cancelled");
        }

        if (currentColumn.isCancelColumn()) {
            throw new DomainException("Card is already cancelled");
        }

        this.boardColumnId = board.getCancelColumn().getId();
    }
}