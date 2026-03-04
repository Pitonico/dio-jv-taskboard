package br.com.dgb.ui;

import br.com.dgb.entities.BoardColumnEntity;
import br.com.dgb.entities.BoardEntity;
import br.com.dgb.enums.BoardColumnKindEnum;
import br.com.dgb.persistences.configs.ConnectionConfig;
import br.com.dgb.services.BoardService;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import static br.com.dgb.enums.BoardColumnKindEnum.*;

public final class MainMenu {

    private static final Scanner scanner = new Scanner(System.in);

    private MainMenu() {
    }

    public static void execute() {
        while (true) {
            System.out.println("-------- Main Menu --------");
            System.out.println("1. Criar um novo board");
            System.out.println("2. Selecionar um board");
            System.out.println("3. Excluir um board");
            System.out.println("4. Sair");

            System.out.print("Digite uma opção: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> createBoard();
                case "2" -> selectBoard();
                case "3" -> deleteBoard();
                case "4" -> System.exit(0);
                default -> System.out.println("Opção inválida");
            }
        }
    }

    private static void createBoard()
    {
        System.out.print("Digite o nome do novo board: ");
        String name = scanner.nextLine();

        BoardEntity board = new BoardEntity();
        board.setName(name);

        System.out.print("Além da coluna inicial, final e de cancelamento, " +
                "digite quantas colunas adicionais deseja (0 para nenhuma): ");
        int additionalColumns = Integer.parseInt(scanner.nextLine());

        List<BoardColumnEntity> columns = new ArrayList<>();

        System.out.print("Informe o nome da coluna inicial: ");
        String initialColumnName = scanner.nextLine();
        BoardColumnEntity initialColumn = createColumn(initialColumnName, INITIAL, 0);
        columns.add(initialColumn);

        for (int i = 0; i < additionalColumns; i++) {
            System.out.print("Informe o nome da coluna de tarefa pendente: ");
            String pendingColumnName = scanner.nextLine();
            BoardColumnEntity pendingColumn = createColumn(pendingColumnName, PENDING, i + 1);
            columns.add(pendingColumn);
        }

        System.out.print("Informe o nome da coluna final: ");
        String finalColumnName = scanner.nextLine();
        BoardColumnEntity finalColumn = createColumn(finalColumnName, FINAL, additionalColumns + 1);
        columns.add(finalColumn);

        System.out.print("Informe o nome da coluna de cancelamento: ");
        String cancelColumnName = scanner.nextLine();
        BoardColumnEntity cancelColumn = createColumn(cancelColumnName, CANCEL, additionalColumns + 2);
        columns.add(cancelColumn);

        board.setColumns(columns);

        try {
            Connection connection = ConnectionConfig.getConnection();
            BoardService service = new BoardService(connection);
            service.insert(board);
            System.out.println("Board inserido com sucesso!");
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private static void selectBoard()
    {
        System.out.print("Informe o ID do board que deseja selecionar: ");
        long id = Long.parseLong(scanner.nextLine());

        try {
            Connection connection = ConnectionConfig.getConnection();
            BoardService service = new BoardService(connection);
            Optional<BoardEntity> optBoard = service.findById(id);

            optBoard.ifPresentOrElse(
                    board -> new BoardMenu(board).execute(),
                    () -> System.out.printf("Nao foi encontrado um board com id %s\n", id));

        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private static void deleteBoard()
    {
        System.out.print("Informe o ID do board para excluir: ");
        long id = Long.parseLong(scanner.nextLine());

        try {
            Connection connection = ConnectionConfig.getConnection();
            BoardService service = new BoardService(connection);
            service.delete(id);
            System.out.println("Board deletado com sucesso!");
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private static BoardColumnEntity createColumn(final String name, final BoardColumnKindEnum kind, final int order)
    {
        BoardColumnEntity column = new BoardColumnEntity();
        column.setName(name);
        column.setKind(kind);
        column.setOrder(order);
        return column;
    }
}
