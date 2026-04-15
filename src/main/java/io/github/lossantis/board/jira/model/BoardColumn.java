package io.github.lossantis.board.jira.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BoardColumn {

    private final Long id;
    private final String name;
    private final int position;
    private final ColumnKind kind;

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