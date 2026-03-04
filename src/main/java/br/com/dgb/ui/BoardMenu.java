package br.com.dgb.ui;

import br.com.dgb.dto.BoardColumnInfoDTO;
import br.com.dgb.dto.CardDetailsDTO;
import br.com.dgb.entities.BoardColumnEntity;
import br.com.dgb.entities.BoardEntity;
import br.com.dgb.entities.CardEntity;
import br.com.dgb.services.BoardColumnService;
import br.com.dgb.services.BoardService;
import br.com.dgb.services.CardService;
import lombok.RequiredArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import static br.com.dgb.persistences.configs.ConnectionConfig.getConnection;

@RequiredArgsConstructor
public class BoardMenu {

    private static final Scanner scanner = new Scanner(System.in);
    private final BoardEntity boardEntity;

    public void execute() {
        try {
            String choice = "";
            while (!choice.equals("9")) {
                System.out.println("-------- Main Menu --------");
                System.out.println("1. Criar um card");
                System.out.println("2. Mover um card");
                System.out.println("3. Bloquear um card");
                System.out.println("4. Desbloquear um card");
                System.out.println("5. Cancelar um card");
                System.out.println("6. Ver board");
                System.out.println("7. Ver coluna com cards");
                System.out.println("8. Ver card");
                System.out.println("9. Voltar para o menu anterior");
                System.out.println("10. Sair");

                System.out.print("Digite uma opção: ");
                choice = scanner.nextLine();

                switch (choice) {
                    case "1" -> createCard();
                    case "2" -> moveCardToNextColumn();
                    case "3" -> blockCard();
                    case "4" -> unblockCard();
                    case "5" -> cancelCard();
                    case "6" -> showBoard();
                    case "7" -> showColumn();
                    case "8" -> showCard();
                    case "9" -> System.out.println("Voltando para o menu anterior");
                    case "10" -> System.exit(0);
                    default -> System.out.println("Opção inválida");
                }
            }
        } catch (SQLException ex) {
            System.out.println("Error no board menu");
            System.out.println("Detalhes: " + ex.getMessage());
        }
    }

    private void createCard() throws SQLException {
        CardEntity card = new CardEntity();
        System.out.print("Digite o título do card: ");
        card.setTitle(scanner.nextLine());
        System.out.print("Digite a descrição do card: ");
        card.setDescription(scanner.nextLine());

        card.setColumn(boardEntity.getInitialColumn());

        try(Connection connection = getConnection()) {
            CardService cardService = new CardService(connection);
            cardService.insert(card);
            System.out.println("Card inserido com sucesso!");
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void moveCardToNextColumn() throws SQLException {
        System.out.print("Informe o id do card que deseja mover para a próxima coluna: ");
        long cardId = Long.parseLong((scanner.nextLine()));
        List<BoardColumnInfoDTO> boardColumnsInfo = boardEntity.getColumns().stream()
                .map(bc -> new BoardColumnInfoDTO(bc.getId(), bc.getOrder(), bc.getKind()))
                .toList();
        try(Connection connection = getConnection()){
            CardService cardService = new CardService(connection);
            cardService.moveToNextColumn(cardId, boardColumnsInfo);
            System.out.printf("Card ID %s movido com sucesso!\n", cardId);
        } catch (RuntimeException ex){
            System.out.println(ex.getMessage());
        }
    }

    private void blockCard() throws SQLException {
        System.out.print("Informe o id do card que será bloqueado: ");
        long cardId = Long.parseLong(scanner.nextLine());
        System.out.print("Informe o motivo do bloqueio do card: ");
        String reason = scanner.nextLine();
        List<BoardColumnInfoDTO> boardColumnsInfo = boardEntity.getColumns().stream()
                .map(bc -> new BoardColumnInfoDTO(bc.getId(), bc.getOrder(), bc.getKind()))
                .toList();
        try(Connection connection = getConnection()){
            CardService cardService = new CardService(connection);
            cardService.block(cardId, reason, boardColumnsInfo);
            System.out.println("Card ID " + cardId + " bloqueado com sucesso");
            System.out.println("Motivo: " + reason);
        } catch (RuntimeException ex){
            System.out.println(ex.getMessage());
        }
    }

    private void unblockCard() throws SQLException {
        System.out.print("Informe o id do card que será desbloqueado: ");
        long cardId = Long.parseLong(scanner.nextLine());
        System.out.print("Informe o motivo do desbloqueio do card: ");
        String reason = scanner.nextLine();
        List<Long> boardColumnsIds = boardEntity.getColumns().stream()
                .map(BoardColumnEntity::getId)
                .toList();
        try(Connection connection = getConnection()){
            CardService cardService = new CardService(connection);
            cardService.unblock(cardId, reason, boardColumnsIds);
            System.out.println("Card ID " + cardId + " desbloqueado com sucesso");
            System.out.println("Motivo: " + reason);
        } catch (RuntimeException ex){
            System.out.println(ex.getMessage());
        }
    }

    private void cancelCard() throws SQLException {
        System.out.print("Informe o id do card que deseja mover para a coluna de cancelamento: ");
        var cardId = Long.parseLong((scanner.nextLine()));
        var cancelColumn = boardEntity.getCancelColumn();
        var boardColumnsInfo = boardEntity.getColumns().stream()
                .map(bc -> new BoardColumnInfoDTO(bc.getId(), bc.getOrder(), bc.getKind()))
                .toList();
        try(var connection = getConnection()){
            CardService cardService = new CardService(connection);
            cardService.cancel(cardId, cancelColumn.getId(), boardColumnsInfo);
            System.out.println("Card ID " + cardId + " movido para a coluna de cancelamento com sucesso!");
        } catch (RuntimeException ex){
            System.out.println(ex.getMessage());
        }
    }

    private void showBoard() throws SQLException {
        try(Connection connection = getConnection()) {
            var optional = new BoardService(connection).showBoardDetails(boardEntity.getId());
            optional.ifPresentOrElse(
                b -> {
                    System.out.printf("Board [%s, %s]\n", b.id(), b.name());
                    b.columnsDTO().forEach(c ->
                        System.out.printf("Coluna [%s] tipo: [%s] tem %s cards\n", c.name(), c.kind(), c.cardsAmount()));
                },
                () -> System.out.println("Nenhum board encontrado!"));
        } catch (RuntimeException ex){
            System.out.println(ex.getMessage());
        }
    }

    private void showColumn() throws SQLException {

        List<Long> columns = boardEntity.getColumns().stream().map(BoardColumnEntity::getId).toList();

        long selectedColumn = -1L;

        while (!columns.contains(selectedColumn)) {
            boardEntity.getColumns().forEach(c ->
                    System.out.printf("%s %s [%s]\n", c.getId(), c.getName(), c.getKind()));
            System.out.printf("Escolha uma coluna do board %s: ", boardEntity.getName());
            selectedColumn = Long.parseLong(scanner.nextLine());
        }
        try(Connection connection = getConnection()) {
            Optional<BoardColumnEntity> column = new BoardColumnService(connection).findById(selectedColumn);
            column.ifPresent(co -> {
                System.out.printf("Coluna %s tipo %s\n", co.getName(), co.getKind());
                co.getCardEntities().forEach(ca ->
                    System.out.printf("Card %s - %s\nDescripton: %s\n", ca.getId(), ca.getTitle(), ca.getDescription()));
            });
        } catch (RuntimeException ex){
            System.out.println(ex.getMessage());
        }
    }

    private void showCard() throws SQLException {
        System.out.print("Informe o id do card que deseja visualizar: ");
        long selectedCardId =  Long.parseLong(scanner.nextLine());

        List<Long> boardColumnsIds = boardEntity.getColumns().stream()
                .map(BoardColumnEntity::getId)
                .toList();

        try(var connection = getConnection()) {
            CardService cardService =  new CardService(connection);

            CardDetailsDTO cardDetailsDTO = cardService.findById(selectedCardId, boardColumnsIds);

            System.out.printf("Card: %s %s\n", cardDetailsDTO.id(), cardDetailsDTO.title());
            System.out.printf("Descrição: %s\n", cardDetailsDTO.description());
            System.out.println(
                    cardDetailsDTO.blocked()
                            ? "Esta bloqueado. Motivo: " + cardDetailsDTO.blockReason()
                            : "Não esta bloqueado");
            System.out.printf("Ja foi bloqueado %s vezes\n", cardDetailsDTO.blocksAmount());
            System.out.printf("Esta no momento na coluna %s - %s\n", cardDetailsDTO.columnId(), cardDetailsDTO.columnName());

        } catch (RuntimeException ex){
            System.out.println(ex.getMessage());
        }
    }
}
