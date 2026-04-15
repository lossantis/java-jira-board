package io.github.lossantis.board.jira.model;

import io.github.lossantis.board.jira.exception.DomainException;
import lombok.Getter;

@Getter
public class BoardColumn {

    private final Long id;
    private final String name;
    private final int position;
    private final ColumnKind kind;

    public BoardColumn(Long id, String name, int position, ColumnKind kind) {
        if (name == null || name.isBlank()) {
            throw new DomainException("Column name is required");
        }

        if (position < 0) {
            throw new DomainException("Column position must be zero or greater");
        }

        if (kind == null) {
            throw new DomainException("Column kind is required");
        }

        this.id = id;
        this.name = name;
        this.position = position;
        this.kind = kind;
    }

    public boolean isInitialColumn() {
        return kind == ColumnKind.INITIAL;
    }

    public boolean isPendingColumn() {
        return kind == ColumnKind.PENDING;
    }

    public boolean isFinalColumn() {
        return kind == ColumnKind.FINAL;
    }

    public boolean isCancelColumn() {
        return kind == ColumnKind.CANCEL;
    }
}
