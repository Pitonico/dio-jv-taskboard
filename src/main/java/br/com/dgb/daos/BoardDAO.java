package br.com.dgb.daos;

import br.com.dgb.entities.BoardEntity;
import lombok.RequiredArgsConstructor;

import java.sql.*;
import java.util.Optional;

@RequiredArgsConstructor
public class BoardDAO {

    private final Connection connection;

    public BoardEntity insert(final BoardEntity entity) throws SQLException {

        String sql = "INSERT INTO BOARDS (name) VALUES (?)";

        try (PreparedStatement preStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preStatement.setString(1, entity.getName());

            int affectedRows = preStatement.executeUpdate();

            if (affectedRows == 0) throw new SQLException("Nenhuma linha foi afetada.");

            try (ResultSet generatedKeys = preStatement.getGeneratedKeys()) {

                if (generatedKeys.next()) entity.setId(generatedKeys.getLong(1));
                else throw new SQLException("Falha ao obter ID do board inserido.");
            }
            return entity;
        }
    }

    public Optional<BoardEntity> findById(final long id) throws SQLException {

        String sql = "SELECT id, name FROM BOARDS WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    BoardEntity board = new BoardEntity();
                    board.setId(rs.getLong("id"));
                    board.setName(rs.getString("name"));
                    return Optional.of(board);
                }
                return Optional.empty();
            }
        }
    }

    public void delete(final long id) throws SQLException {

        String sql = "DELETE FROM BOARDS WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            int rowsDeleted = statement.executeUpdate();

            if (rowsDeleted == 0) throw new SQLException("Nenhuma linha foi afetada.");
        }
    }
}
