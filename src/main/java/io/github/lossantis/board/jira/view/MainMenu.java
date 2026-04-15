package io.github.lossantis.board.jira.view;

import io.github.lossantis.board.jira.controller.BoardController;
import io.github.lossantis.board.jira.controller.CardController;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.Scanner;

@AllArgsConstructor
public class MainMenu {

    private final BoardController boardController;
    private final CardController cardController;

    public void execute() {
        Scanner scanner = new Scanner(System.in).useDelimiter("\n");

        while (true) {
            try {
                System.out.println("1 - Criar novo board");
                System.out.println("2 - Selecionar board");
                System.out.println("3 - Excluir board");
                System.out.println("4 - Sair");

                int option = Integer.parseInt(scanner.next().trim());

                switch (option) {
                    case 1 -> createBoard(scanner);
                    case 2 -> selectBoard(scanner);
                    case 3 -> deleteBoard(scanner);
                    case 4 -> {
                        return;
                    }
                    default -> System.out.println("Opção inválida");
                }
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private void createBoard(Scanner scanner) throws Exception {
        System.out.println("Nome do board:");
        String boardName = scanner.next();

        System.out.println("Nome da coluna inicial:");
        String initialColumnName = scanner.next();

        System.out.println("Quantas colunas pendentes?");
        int pendingCount = Integer.parseInt(scanner.next().trim());

        if (pendingCount < 1) {
            throw new IllegalArgumentException("Board precisa ter pelo menos 1 coluna pendente");
        }

        var pendingNames = new ArrayList<String>();
        for (int i = 0; i < pendingCount; i++) {
            System.out.println("Nome da coluna pendente " + (i + 1) + ":");
            pendingNames.add(scanner.next());
        }

        System.out.println("Nome da coluna final:");
        String finalColumnName = scanner.next();

        System.out.println("Nome da coluna de cancelamento:");
        String cancelColumnName = scanner.next();

        Long boardId = boardController.createBoard(
                boardName,
                initialColumnName,
                pendingNames,
                finalColumnName,
                cancelColumnName
        );

        System.out.println("Board criado com id " + boardId);
    }

    private void selectBoard(Scanner scanner) throws Exception {
        System.out.println("Informe o id do board:");
        Long boardId = Long.parseLong(scanner.next().trim());

        boardController.getBoard(boardId);

        new BoardMenu(boardId, boardController, cardController).execute();
    }

    private void deleteBoard(Scanner scanner) throws Exception {
        System.out.println("Informe o id do board:");
        Long boardId = Long.parseLong(scanner.next().trim());

        boolean deleted = boardController.deleteBoard(boardId);

        if (deleted) {
            System.out.println("Board excluído com sucesso");
        } else {
            System.out.println("Board não encontrado");
        }
    }
}