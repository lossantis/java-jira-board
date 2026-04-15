package io.github.lossantis.board.jira.model;

import io.github.lossantis.board.jira.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CardTest {

    @Test
    void shouldRejectCardWithoutCreationDate() {
        assertThrows(DomainException.class, () -> new Card(
                1L,
                "Title",
                "Description",
                null,
                1L,
                false
        ));
    }

    @Test
    void shouldRejectCardWithoutBoardColumn() {
        assertThrows(DomainException.class, () -> new Card(
                1L,
                "Title",
                "Description",
                LocalDateTime.now(),
                null,
                false
        ));
    }

    @Test
    void shouldMoveCardFollowingBoardOrder() {
        Board board = boardWithPendingColumns();
        Card card = cardInColumn(1L, false);

        card.moveToNext(board);
        assertEquals(2L, card.getBoardColumnId());

        card.moveToNext(board);
        assertEquals(3L, card.getBoardColumnId());

        card.moveToNext(board);
        assertEquals(4L, card.getBoardColumnId());
    }

    @Test
    void shouldRejectMovingBlockedCard() {
        Card card = cardInColumn(2L, true);

        assertThrows(DomainException.class, () -> card.moveToNext(boardWithPendingColumns()));
    }

    @Test
    void shouldCancelCardFromAnyNonFinalColumn() {
        Board board = boardWithPendingColumns();

        Card fromInitial = cardInColumn(1L, false);
        fromInitial.cancel(board);
        assertEquals(5L, fromInitial.getBoardColumnId());

        Card fromPending = cardInColumn(3L, false);
        fromPending.cancel(board);
        assertEquals(5L, fromPending.getBoardColumnId());
    }

    @Test
    void shouldRejectCancellingCardInFinalColumn() {
        Card card = cardInColumn(4L, false);

        assertThrows(DomainException.class, () -> card.cancel(boardWithPendingColumns()));
    }

    @Test
    void shouldRequireCardToBeUnblockedBeforeMoving() {
        Board board = boardWithPendingColumns();
        Card card = cardInColumn(2L, false);

        card.block(board.findColumnById(card.getBoardColumnId()));
        assertTrue(card.isBlocked());
        assertThrows(DomainException.class, () -> card.moveToNext(board));

        card.unblock();
        assertFalse(card.isBlocked());
        card.moveToNext(board);
        assertEquals(3L, card.getBoardColumnId());
    }

    private static Board boardWithPendingColumns() {
        return new Board(1L, "Board", List.of(
                new BoardColumn(1L, "Backlog", 0, ColumnKind.INITIAL),
                new BoardColumn(2L, "Analysis", 1, ColumnKind.PENDING),
                new BoardColumn(3L, "Development", 2, ColumnKind.PENDING),
                new BoardColumn(4L, "Done", 3, ColumnKind.FINAL),
                new BoardColumn(5L, "Cancelled", 4, ColumnKind.CANCEL)
        ));
    }

    private static Card cardInColumn(Long columnId, boolean blocked) {
        return new Card(1L, "Title", "Description", LocalDateTime.now(), columnId, blocked);
    }
}
