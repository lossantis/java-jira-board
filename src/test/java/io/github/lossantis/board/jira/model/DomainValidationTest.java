package io.github.lossantis.board.jira.model;

import io.github.lossantis.board.jira.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DomainValidationTest {

    @Test
    void shouldRejectBlankColumnName() {
        assertThrows(DomainException.class, () -> new BoardColumn(null, "   ", 0, ColumnKind.PENDING));
    }

    @Test
    void shouldRejectColumnWithNegativePosition() {
        assertThrows(DomainException.class, () -> new BoardColumn(null, "Doing", -1, ColumnKind.PENDING));
    }

    @Test
    void shouldRejectColumnWithoutKind() {
        assertThrows(DomainException.class, () -> new BoardColumn(null, "Doing", 0, null));
    }

    @Test
    void shouldRejectBlankCardTitle() {
        assertThrows(DomainException.class, () -> new Card(
                1L,
                " ",
                "Description",
                LocalDateTime.now(),
                1L,
                false
        ));
    }

    @Test
    void shouldRejectBlankCardDescription() {
        assertThrows(DomainException.class, () -> new Card(
                1L,
                "Title",
                "",
                LocalDateTime.now(),
                1L,
                false
        ));
    }
}
