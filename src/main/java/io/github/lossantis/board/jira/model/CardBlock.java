package io.github.lossantis.board.jira.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class CardBlock {

    private final Long id;
    private final Long cardId;
    private final String blockReason;
    private final String unblockReason;
    private final LocalDateTime blockedAt;
    private final LocalDateTime unblockedAt;
}