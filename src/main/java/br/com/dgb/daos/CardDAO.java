package br.com.dgb.daos;

import br.com.dgb.dto.CardDetailsDTO;
import br.com.dgb.entities.CardEntity;
import br.com.dgb.persistences.utils.OffsetDateTimeConverter;
import lombok.RequiredArgsConstructor;

import java.sql.*;
import java.util.Optional;

import static java.util.Objects.nonNull;

@RequiredArgsConstructor
public class CardDAO {

    private final Connection connection;

    public void insert(final CardEntity card) throws SQLException {
        var sql = "INSERT INTO CARDS (title, description, board_column_id) VALUES (?, ?, ?)";

        try(var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, card.getTitle());
            statement.setString(2, card.getDescription());
            statement.setLong(3, card.getColumn().getId());

            int executedUpdate = statement.executeUpdate();
            if (executedUpdate == 0) return;

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) card.setId(generatedKeys.getLong(1));
                else throw new SQLException("Falha ao obter ID do card inserido.");
            }
        }
    }

    public Optional<CardDetailsDTO> findById(final long id) throws SQLException {
        String sql =
            """
                SELECT
                    c.id,
                    c.title,
                    c.description,
                    c.board_column_id,
                    b.blocked_at,
                    b.block_reason,
                    bc.name,
                    (
                        SELECT COUNT(*)
                        FROM BLOCKS sub_b
                        WHERE sub_b.card_id = c.id
                    ) AS blocks_amount
                FROM CARDS c
                INNER JOIN BOARDS_COLUMNS bc
                    ON bc.id = c.board_column_id
                LEFT JOIN BLOCKS b
                    ON b.card_id = c.id
                    AND b.unblocked_at IS NULL
                WHERE c.id = ?;
            """;
        try(var statement = connection.prepareStatement(sql))  {
            statement.setLong(1, id);
            ResultSet rs = statement.executeQuery();
            if(rs.next()) {
                var dto = new CardDetailsDTO(
                        rs.getLong("c.id"),
                        rs.getString("c.title"),
                        rs.getString("c.description"),
                        nonNull(rs.getString("b.block_reason")),
                        OffsetDateTimeConverter.toOffsetDateTime(rs.getTimestamp("b.blocked_at")),
                        rs.getString("b.block_reason"),
                        rs.getInt("blocks_amount"),
                        rs.getLong("c.board_column_id"),
                        rs.getString("bc.name")
                );
                return Optional.of(dto);
            }
            return Optional.empty();
        }
    }

    public void moveToColumn(final Long columnId, final Long cardId) throws SQLException{
        var sql = "UPDATE CARDS SET board_column_id = ? WHERE id = ?;";
        try(var statement = connection.prepareStatement(sql)){
            var i = 1;
            statement.setLong(i++, columnId);
            statement.setLong(i, cardId);
            statement.executeUpdate();
        }
    }
}
