package io.github.lossantis.board.jira.service;

import io.github.lossantis.board.jira.exception.NotFoundException;
import io.github.lossantis.board.jira.model.Board;
import io.github.lossantis.board.jira.model.BoardColumn;
import io.github.lossantis.board.jira.model.ColumnKind;
import io.github.lossantis.board.jira.repository.BoardRepository;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
public class BoardService {

    private static final Logger log = LoggerFactory.getLogger(BoardService.class);

    private final BoardRepository boardRepository;
    private final Connection connection;

    public Long createBoard(String boardName, String initialColumnName, List<String> pendingColumnNames,
                            String finalColumnName, String cancelColumnName) throws Exception {

        var columns = new ArrayList<BoardColumn>();
        int position = 0;

        columns.add(new BoardColumn(null, initialColumnName, position++, ColumnKind.INITIAL));

        for (String pendingName : pendingColumnNames) {
            columns.add(new BoardColumn(null, pendingName, position++, ColumnKind.PENDING));
        }

        columns.add(new BoardColumn(null, finalColumnName, position++, ColumnKind.FINAL));
        columns.add(new BoardColumn(null, cancelColumnName, position, ColumnKind.CANCEL));

        Board board = new Board(null, boardName, columns);

        try {
            Long boardId = boardRepository.save(board);
            connection.commit();
            log.info("Board created with id={}", boardId);
            return boardId;
        } catch (Exception e) {
            connection.rollback();
            throw e;
        }
    }

    public Board findById(Long boardId) throws Exception {
        return boardRepository.findById(boardId)
                .orElseThrow(() -> new NotFoundException("Board not found"));
    }

    public boolean deleteBoard(Long boardId) throws Exception {
        try {
            boolean deleted = boardRepository.delete(boardId);
            connection.commit();
            return deleted;
        } catch (Exception e) {
            connection.rollback();
            throw e;
        }
    }
}