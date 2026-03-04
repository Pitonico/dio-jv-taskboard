package br.com.dgb.daos;

import br.com.dgb.dto.BoardColumnDTO;
import br.com.dgb.entities.BoardColumnEntity;
import br.com.dgb.entities.CardEntity;
import lombok.RequiredArgsConstructor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static br.com.dgb.enums.BoardColumnKindEnum.findEnumByName;
import static java.util.Objects.isNull;

@RequiredArgsConstructor
public class BoardColumnDAO {

    private final Connection connection;

    public void insert(final BoardColumnEntity entity) throws SQLException {
        String sql = "INSERT INTO BOARDS_COLUMNS (name, `order`, kind, board_id) VALUES (?, ?, ?, ?)";

        try (PreparedStatement preparedStatement = connection
            .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, entity.getName());
            preparedStatement.setInt(2, entity.getOrder());
            preparedStatement.setString(3, entity.getKind().name());
            preparedStatement.setLong(4, entity.getBoardEntity().getId());

            int affectedRows = preparedStatement.executeUpdate();

            if (affectedRows == 0) throw new SQLException("Falha ao inserir uma coluna, nenhuma linha afetada.");

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) entity.setId(generatedKeys.getInt(1));

            } catch (SQLException ex) {
                throw new SQLException("Falha ao obter ID da coluna inserida.");
            }
        }
    }

    public List<BoardColumnEntity> findByBoardId(final long boardId) throws SQLException {

        List<BoardColumnEntity> columns = new ArrayList<>();

        String sql = "SELECT * FROM BOARDS_COLUMNS WHERE board_id = ? ORDER BY `order`";

        try(PreparedStatement preStatement = connection.prepareStatement(sql)) {

            preStatement.setLong(1, boardId);
            ResultSet resultSet = preStatement.executeQuery();

            while(resultSet.next()) {
                BoardColumnEntity entity = new BoardColumnEntity();
                entity.setId(resultSet.getLong("id"));
                entity.setName(resultSet.getString("name"));
                entity.setOrder(resultSet.getInt("order"));
                entity.setKind(findEnumByName(resultSet.getString("kind")));

                columns.add(entity);
            }
            return columns;
        }
    }

    public Optional<BoardColumnEntity> findById(final long id) throws SQLException {

        String sql =
            """
                SELECT
                   bc.name,
                   bc.kind,
                   c.id,
                   c.title,
                   c.description
                FROM BOARDS_COLUMNS bc
                LEFT JOIN CARDS c
                    ON c.board_column_id = bc.id
                WHERE bc.id = ?;
            """;

        try(PreparedStatement preStatement = connection.prepareStatement(sql)) {

            preStatement.setLong(1, id);
            ResultSet resultSet = preStatement.executeQuery();

            if(resultSet.next()) {
                var entity = new BoardColumnEntity();
                entity.setName(resultSet.getString("bc.name"));
                entity.setKind(findEnumByName(resultSet.getString("bc.kind")));

                do {
                    var card = new CardEntity();
                    if (isNull(resultSet.getString("c.title"))){
                        break;
                    }
                    card.setId(resultSet.getLong("c.id"));
                    card.setTitle(resultSet.getString("c.title"));
                    card.setDescription(resultSet.getString("c.description"));
                    entity.getCardEntities().add(card);
                } while (resultSet.next());

                return Optional.of(entity);
            }
            return Optional.empty();
        }
    }

    public List<BoardColumnDTO> findByBoardIdWithDetails(final long boardId) throws SQLException {

        List<BoardColumnDTO> dtos = new ArrayList<>();

        String sql =
            """
                SELECT
                    bc.id,
                    bc.name,
                    bc.kind,
                    COUNT(c.id) AS cards_amount
                FROM BOARDS_COLUMNS AS bc
                LEFT JOIN CARDS AS c
                    ON c.board_column_id = bc.id
                WHERE bc.board_id = ?
                GROUP BY
                    bc.id,
                    bc.name,
                    bc.kind
                ORDER BY bc.`order`;
            """;

        try(PreparedStatement preStatement = connection.prepareStatement(sql,  Statement.RETURN_GENERATED_KEYS)) {

            preStatement.setLong(1, boardId);
            ResultSet resultSet = preStatement.executeQuery();

            while(resultSet.next()) {
                BoardColumnDTO dto = new BoardColumnDTO(
                        resultSet.getLong("bc.id"),
                        resultSet.getString("bc.name"),
                        findEnumByName(resultSet.getString("bc.kind")),
                        resultSet.getInt("cards_amount")
                );

                dtos.add(dto);
            }
            return dtos;
        }
    }
}
