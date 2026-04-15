package io.github.lossantis.board.jira.model;

import io.github.lossantis.board.jira.exception.DomainException;
import lombok.Getter;

import java.util.Comparator;
import java.util.List;

@Getter
public class Board {

    private final Long id;
    private final String name;
    private final List<BoardColumn> columns;

    public Board(Long id, String name, List<BoardColumn> columns) {
        this.id = id;
        this.name = name;
        this.columns = columns.stream()
                .sorted(Comparator.comparingInt(BoardColumn::getPosition))
                .toList();

        validateStructure();
    }

    private void validateStructure() {
        if (name == null || name.isBlank()) {
            throw new DomainException("Board name is required");
        }

        if (columns == null || columns.size() < 4) {
            throw new DomainException("Board must have at least 4 columns");
        }

        long initialCount = columns.stream().filter(BoardColumn::isInitialColumn).count();
        long finalCount = columns.stream().filter(BoardColumn::isFinalColumn).count();
        long cancelCount = columns.stream().filter(BoardColumn::isCancelColumn).count();
        long pendingCount = columns.stream().filter(BoardColumn::isPendingColumn).count();

        if (initialCount != 1) {
            throw new DomainException("Board must have exactly one INITIAL column");
        }

        if (finalCount != 1) {
            throw new DomainException("Board must have exactly one FINAL column");
        }

        if (cancelCount != 1) {
            throw new DomainException("Board must have exactly one CANCEL column");
        }

        if (pendingCount < 1) {
            throw new DomainException("Board must have at least one PENDING column");
        }

        if (!columns.get(0).isInitialColumn()) {
            throw new DomainException("INITIAL column must be the first");
        }

        if (!columns.get(columns.size() - 2).isFinalColumn()) {
            throw new DomainException("FINAL column must be the penultimate");
        }

        if (!columns.get(columns.size() - 1).isCancelColumn()) {
            throw new DomainException("CANCEL column must be the last");
        }
    }

    public BoardColumn getInitialColumn() {
        return columns.stream()
                .filter(BoardColumn::isInitialColumn)
                .findFirst()
                .orElseThrow(() -> new DomainException("Initial column not found"));
    }

    public BoardColumn getCancelColumn() {
        return columns.stream()
                .filter(BoardColumn::isCancelColumn)
                .findFirst()
                .orElseThrow(() -> new DomainException("Cancel column not found"));
    }

    public BoardColumn findColumnById(Long columnId) {
        return columns.stream()
                .filter(c -> c.getId().equals(columnId))
                .findFirst()
                .orElseThrow(() -> new DomainException("Column does not belong to this board"));
    }

    public BoardColumn nextColumnOf(Long currentColumnId) {
        BoardColumn currentColumn = findColumnById(currentColumnId);

        return columns.stream()
                .filter(c -> c.getPosition() == currentColumn.getPosition() + 1)
                .findFirst()
                .orElseThrow(() -> new DomainException("Next column not found"));
    }
}