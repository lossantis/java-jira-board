package io.github.lossantis.board.jira.model;

import io.github.lossantis.board.jira.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoardTest {

    @Test
    void shouldAllowBoardWithOnlyRequiredColumns() {
        assertDoesNotThrow(() -> new Board(1L, "Board", List.of(
                new BoardColumn(3L, "Cancelled", 2, ColumnKind.CANCEL),
                new BoardColumn(2L, "Done", 1, ColumnKind.FINAL),
                new BoardColumn(1L, "Backlog", 0, ColumnKind.INITIAL)
        )));
    }

    @Test
    void shouldSortColumnsByPosition() {
        Board board = new Board(1L, "Board", List.of(
                new BoardColumn(4L, "Done", 2, ColumnKind.FINAL),
                new BoardColumn(3L, "Doing", 1, ColumnKind.PENDING),
                new BoardColumn(5L, "Cancelled", 3, ColumnKind.CANCEL),
                new BoardColumn(2L, "Backlog", 0, ColumnKind.INITIAL)
        ));

        assertEquals(List.of("Backlog", "Doing", "Done", "Cancelled"),
                board.getColumns().stream().map(BoardColumn::getName).toList());
    }

    @Test
    void shouldRejectBlankBoardName() {
        assertThrows(DomainException.class, () -> new Board(1L, "  ", List.of(
                new BoardColumn(1L, "Backlog", 0, ColumnKind.INITIAL),
                new BoardColumn(2L, "Done", 1, ColumnKind.FINAL),
                new BoardColumn(3L, "Cancelled", 2, ColumnKind.CANCEL)
        )));
    }

    @Test
    void shouldRejectBoardWithLessThanThreeColumns() {
        assertThrows(DomainException.class, () -> new Board(1L, "Board", List.of(
                new BoardColumn(1L, "Backlog", 0, ColumnKind.INITIAL),
                new BoardColumn(2L, "Done", 1, ColumnKind.FINAL)
        )));
    }

    @Test
    void shouldRejectBoardWithoutInitialColumn() {
        assertThrows(DomainException.class, () -> new Board(1L, "Board", List.of(
                new BoardColumn(1L, "Doing", 0, ColumnKind.PENDING),
                new BoardColumn(2L, "Done", 1, ColumnKind.FINAL),
                new BoardColumn(3L, "Cancelled", 2, ColumnKind.CANCEL)
        )));
    }

    @Test
    void shouldRejectBoardWithMoreThanOneFinalColumn() {
        assertThrows(DomainException.class, () -> new Board(1L, "Board", List.of(
                new BoardColumn(1L, "Backlog", 0, ColumnKind.INITIAL),
                new BoardColumn(2L, "Done", 1, ColumnKind.FINAL),
                new BoardColumn(3L, "Released", 2, ColumnKind.FINAL),
                new BoardColumn(4L, "Cancelled", 3, ColumnKind.CANCEL)
        )));
    }

    @Test
    void shouldRejectBoardWithMoreThanOneInitialColumn() {
        assertThrows(DomainException.class, () -> new Board(1L, "Board", List.of(
                new BoardColumn(1L, "Backlog", 0, ColumnKind.INITIAL),
                new BoardColumn(2L, "Ready", 1, ColumnKind.INITIAL),
                new BoardColumn(3L, "Done", 2, ColumnKind.FINAL),
                new BoardColumn(4L, "Cancelled", 3, ColumnKind.CANCEL)
        )));
    }

    @Test
    void shouldRejectBoardWithoutCancelColumn() {
        assertThrows(DomainException.class, () -> new Board(1L, "Board", List.of(
                new BoardColumn(1L, "Backlog", 0, ColumnKind.INITIAL),
                new BoardColumn(2L, "Doing", 1, ColumnKind.PENDING),
                new BoardColumn(3L, "Done", 2, ColumnKind.FINAL)
        )));
    }

    @Test
    void shouldAllowMultiplePendingColumns() {
        assertDoesNotThrow(() -> new Board(1L, "Board", List.of(
                new BoardColumn(1L, "Backlog", 0, ColumnKind.INITIAL),
                new BoardColumn(2L, "Analysis", 1, ColumnKind.PENDING),
                new BoardColumn(3L, "Development", 2, ColumnKind.PENDING),
                new BoardColumn(4L, "Done", 3, ColumnKind.FINAL),
                new BoardColumn(5L, "Cancelled", 4, ColumnKind.CANCEL)
        )));
    }

    @Test
    void shouldRejectBoardWhenInitialIsNotFirst() {
        assertThrows(DomainException.class, () -> new Board(1L, "Board", List.of(
                new BoardColumn(1L, "Doing", 0, ColumnKind.PENDING),
                new BoardColumn(2L, "Backlog", 1, ColumnKind.INITIAL),
                new BoardColumn(3L, "Done", 2, ColumnKind.FINAL),
                new BoardColumn(4L, "Cancelled", 3, ColumnKind.CANCEL)
        )));
    }

    @Test
    void shouldRejectBoardWhenFinalIsNotPenultimate() {
        assertThrows(DomainException.class, () -> new Board(1L, "Board", List.of(
                new BoardColumn(1L, "Backlog", 0, ColumnKind.INITIAL),
                new BoardColumn(2L, "Done", 1, ColumnKind.FINAL),
                new BoardColumn(3L, "Doing", 2, ColumnKind.PENDING),
                new BoardColumn(4L, "Cancelled", 3, ColumnKind.CANCEL)
        )));
    }

    @Test
    void shouldRejectBoardWhenCancelIsNotLast() {
        assertThrows(DomainException.class, () -> new Board(1L, "Board", List.of(
                new BoardColumn(1L, "Backlog", 0, ColumnKind.INITIAL),
                new BoardColumn(2L, "Cancelled", 1, ColumnKind.CANCEL),
                new BoardColumn(3L, "Done", 2, ColumnKind.FINAL),
                new BoardColumn(4L, "Review", 3, ColumnKind.PENDING)
        )));
    }
}
