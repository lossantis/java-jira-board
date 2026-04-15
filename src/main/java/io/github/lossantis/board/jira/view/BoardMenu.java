package io.github.lossantis.board.jira.view;

import io.github.lossantis.board.jira.controller.BoardController;
import io.github.lossantis.board.jira.controller.CardController;
import lombok.AllArgsConstructor;

import java.util.Scanner;

@AllArgsConstructor
public class BoardMenu {

    private final Long boardId;
    private final BoardController boardController;
    private final CardController cardController;

    public void execute() {
        Scanner scanner = new Scanner(System.in).useDelimiter("\n");

        while (true) {
            try {
                System.out.println();
                System.out.println("1 - Mostrar board");
                System.out.println("2 - Criar card");
                System.out.println("3 - Mover card para próxima coluna");
                System.out.println("4 - Cancelar card");
                System.out.println("5 - Bloquear card");
                System.out.println("6 - Desbloquear card");
                System.out.println("7 - Mostrar card");
                System.out.println("8 - Fechar board");

                int option = Integer.parseInt(scanner.next().trim());

                switch (option) {
                    case 1 -> showBoard();
                    case 2 -> createCard(scanner);
                    case 3 -> moveCard(scanner);
                    case 4 -> cancelCard(scanner);
                    case 5 -> blockCard(scanner);
                    case 6 -> unblockCard(scanner);
                    case 7 -> showCard(scanner);
                    case 8 -> {
                        return;
                    }
                    default -> System.out.println("Opção inválida");
                }
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private void showBoard() throws Exception {
        var board = boardController.getBoard(boardId);
        System.out.println("Board: " + board.getName());

        for (var column : board.getColumns()) {
            System.out.printf("id=%d | nome=%s | tipo=%s | posição=%d%n",
                    column.getId(),
                    column.getName(),
                    column.getKind(),
                    column.getPosition());
        }
    }

    private void createCard(Scanner scanner) throws Exception {
        System.out.println("Título:");
        String title = scanner.next();

        System.out.println("Descrição:");
        String description = scanner.next();

        Long cardId = cardController.createCard(boardId, title, description);
        System.out.println("Card criado com id " + cardId);
    }

    private void moveCard(Scanner scanner) throws Exception {
        System.out.println("Id do card:");
        Long cardId = Long.parseLong(scanner.next().trim());

        cardController.moveToNextColumn(boardId, cardId);
        System.out.println("Card movido");
    }

    private void cancelCard(Scanner scanner) throws Exception {
        System.out.println("Id do card:");
        Long cardId = Long.parseLong(scanner.next().trim());

        cardController.cancelCard(boardId, cardId);
        System.out.println("Card cancelado");
    }

    private void blockCard(Scanner scanner) throws Exception {
        System.out.println("Id do card:");
        Long cardId = Long.parseLong(scanner.next().trim());

        System.out.println("Motivo do bloqueio:");
        String reason = scanner.next();

        cardController.blockCard(boardId, cardId, reason);
        System.out.println("Card bloqueado");
    }

    private void unblockCard(Scanner scanner) throws Exception {
        System.out.println("Id do card:");
        Long cardId = Long.parseLong(scanner.next().trim());

        System.out.println("Motivo do desbloqueio:");
        String reason = scanner.next();

        cardController.unblockCard(boardId, cardId, reason);
        System.out.println("Card desbloqueado");
    }

    private void showCard(Scanner scanner) throws Exception {
        System.out.println("Id do card:");
        Long cardId = Long.parseLong(scanner.next().trim());

        var card = cardController.getCard(boardId, cardId);

        System.out.println("Card id: " + card.getId());
        System.out.println("Título: " + card.getTitle());
        System.out.println("Descrição: " + card.getDescription());
        System.out.println("Criado em: " + card.getCreatedAt());
        System.out.println("Coluna atual: " + card.getBoardColumnId());
        System.out.println("Bloqueado: " + card.isBlocked());
    }
}
