package io.github.lossantis.board.jira.controller;

import io.github.lossantis.board.jira.model.Board;
import io.github.lossantis.board.jira.service.BoardService;
import lombok.AllArgsConstructor;

import java.util.List;

@AllArgsConstructor
public class BoardController {

    private final BoardService boardService;

    public Long createBoard(String boardName, String initialColumnName, List<String> pendingColumnNames,
                            String finalColumnName, String cancelColumnName) throws Exception {
        return boardService.createBoard(boardName, initialColumnName, pendingColumnNames, finalColumnName, cancelColumnName);
    }

    public Board getBoard(Long boardId) throws Exception {
        return boardService.findById(boardId);
    }

    public boolean deleteBoard(Long boardId) throws Exception {
        return boardService.deleteBoard(boardId);
    }
}