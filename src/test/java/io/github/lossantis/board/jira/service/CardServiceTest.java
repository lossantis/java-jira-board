package io.github.lossantis.board.jira.service;

import io.github.lossantis.board.jira.exception.DomainException;
import io.github.lossantis.board.jira.exception.NotFoundException;
import io.github.lossantis.board.jira.model.Board;
import io.github.lossantis.board.jira.model.BoardColumn;
import io.github.lossantis.board.jira.model.Card;
import io.github.lossantis.board.jira.model.CardBlock;
import io.github.lossantis.board.jira.model.ColumnKind;
import io.github.lossantis.board.jira.repository.BoardRepository;
import io.github.lossantis.board.jira.repository.CardBlockRepository;
import io.github.lossantis.board.jira.repository.CardRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CardServiceTest {

    @Test
    void shouldRejectCardLookupOutsideSelectedBoard() throws Exception {
        CardService service = new CardService(
                new InMemoryCardRepository(Map.of(99L, card(99L, 21L, false))),
                new InMemoryBoardRepository(Map.of(1L, board(1L, 10L), 2L, board(2L, 20L))),
                new InMemoryCardBlockRepository(),
                trackingConnection(new AtomicInteger(), new AtomicInteger())
        );

        assertThrows(NotFoundException.class, () -> service.findById(1L, 99L));
    }

    @Test
    void shouldRejectUnblockOutsideSelectedBoard() throws Exception {
        AtomicInteger commits = new AtomicInteger();
        AtomicInteger rollbacks = new AtomicInteger();

        CardService service = new CardService(
                new InMemoryCardRepository(Map.of(99L, card(99L, 21L, true))),
                new InMemoryBoardRepository(Map.of(1L, board(1L, 10L), 2L, board(2L, 20L))),
                new InMemoryCardBlockRepository(),
                trackingConnection(commits, rollbacks)
        );

        assertThrows(NotFoundException.class, () -> service.unblockCard(1L, 99L, "done"));
        assertEquals(0, commits.get());
        assertEquals(0, rollbacks.get());
    }

    @Test
    void shouldRequireBlockReason() throws Exception {
        AtomicInteger commits = new AtomicInteger();
        AtomicInteger rollbacks = new AtomicInteger();

        CardService service = new CardService(
                new InMemoryCardRepository(Map.of(10L, card(10L, 11L, false))),
                new InMemoryBoardRepository(Map.of(1L, board(1L, 10L))),
                new InMemoryCardBlockRepository(),
                trackingConnection(commits, rollbacks)
        );

        assertThrows(DomainException.class, () -> service.blockCard(1L, 10L, "   "));
        assertEquals(0, commits.get());
        assertEquals(0, rollbacks.get());
    }

    @Test
    void shouldRequireUnblockReason() throws Exception {
        AtomicInteger commits = new AtomicInteger();
        AtomicInteger rollbacks = new AtomicInteger();

        CardService service = new CardService(
                new InMemoryCardRepository(Map.of(10L, card(10L, 11L, true))),
                new InMemoryBoardRepository(Map.of(1L, board(1L, 10L))),
                new InMemoryCardBlockRepository(),
                trackingConnection(commits, rollbacks)
        );

        assertThrows(DomainException.class, () -> service.unblockCard(1L, 10L, "   "));
        assertEquals(0, commits.get());
        assertEquals(0, rollbacks.get());
    }

    private static Board board(Long boardId, Long baseColumnId) {
        return new Board(boardId, "Board " + boardId, List.of(
                new BoardColumn(baseColumnId, "Backlog", 0, ColumnKind.INITIAL),
                new BoardColumn(baseColumnId + 1, "Doing", 1, ColumnKind.PENDING),
                new BoardColumn(baseColumnId + 2, "Done", 2, ColumnKind.FINAL),
                new BoardColumn(baseColumnId + 3, "Cancelled", 3, ColumnKind.CANCEL)
        ));
    }

    private static Card card(Long cardId, Long columnId, boolean blocked) {
        return new Card(cardId, "Title", "Description", LocalDateTime.now(), columnId, blocked);
    }

    private static Connection trackingConnection(AtomicInteger commits, AtomicInteger rollbacks) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "commit" -> {
                        commits.incrementAndGet();
                        yield null;
                    }
                    case "rollback" -> {
                        rollbacks.incrementAndGet();
                        yield null;
                    }
                    case "close" -> null;
                    case "isClosed" -> false;
                    case "unwrap" -> throw new SQLException("Not a wrapper");
                    case "isWrapperFor" -> false;
                    default -> throw new UnsupportedOperationException(method.getName());
                }
        );
    }

    private record InMemoryBoardRepository(Map<Long, Board> boards) implements BoardRepository {

        @Override
        public Long save(Board board) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<Board> findById(Long id) {
            return Optional.ofNullable(boards.get(id));
        }

        @Override
        public boolean delete(Long id) {
            throw new UnsupportedOperationException();
        }
    }

    private static final class InMemoryCardRepository implements CardRepository {

        private final Map<Long, Card> cards;

        private InMemoryCardRepository(Map<Long, Card> cards) {
            this.cards = cards;
        }

        @Override
        public Long save(Card card) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void update(Card card) {
            cards.put(card.getId(), card);
        }

        @Override
        public Optional<Card> findById(Long id) {
            return Optional.ofNullable(cards.get(id));
        }
    }

    private static final class InMemoryCardBlockRepository implements CardBlockRepository {

        @Override
        public void createBlock(Long cardId, String reason) {
        }

        @Override
        public void finishBlock(Long cardId, String reason) {
        }

        @Override
        public List<CardBlock> findByCardId(Long cardId) {
            return List.of();
        }
    }
}
