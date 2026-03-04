package br.com.dgb.services;

import br.com.dgb.daos.BoardColumnDAO;
import br.com.dgb.daos.BoardDAO;
import br.com.dgb.dto.BoardColumnDTO;
import br.com.dgb.dto.BoardDetailsDTO;
import br.com.dgb.entities.BoardColumnEntity;
import br.com.dgb.entities.BoardEntity;
import lombok.RequiredArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class BoardService {

    private final Connection connection;

    public void insert(final BoardEntity requestBody) {

        BoardDAO boardDAO = new BoardDAO(connection);
        BoardColumnDAO columnDAO = new BoardColumnDAO(connection);

        try {
            BoardEntity entity = boardDAO.insert(requestBody);

            List<BoardColumnEntity> columns = requestBody.getColumns()
                    .stream()
                    .peek(c -> c.setBoardEntity(entity))
                    .toList();

            for (BoardColumnEntity column : columns) { columnDAO.insert(column); }

            connection.commit();
        } catch (SQLException ex) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                throw new RuntimeException("Erro ao fazer rollback: " + rollbackEx.getMessage());
            }
            throw new RuntimeException("Erro ao inserir board: " + ex.getMessage());
        }
    }

    public Optional<BoardEntity> findById(final long id) {

        BoardDAO boardDAO = new BoardDAO(connection);
        BoardColumnDAO columnDAO = new BoardColumnDAO(connection);

        Optional<BoardEntity> boardEntity;

        try {
            boardEntity = boardDAO.findById(id);

            if(boardEntity.isPresent()) {
                BoardEntity entity = boardEntity.get();

                entity.setColumns(columnDAO.findByBoardId(entity.getId()));

                return Optional.of(entity);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar board no banco.");
        }

        return Optional.empty();
    }

    public void delete(final long id) {

        BoardDAO boardDAO = new BoardDAO(connection);

        try {
            boardDAO.delete(id);
            connection.commit();
        } catch (SQLException ex) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                throw new RuntimeException("Erro ao fazer rollback: " + rollbackEx.getMessage());
            }
            throw new RuntimeException("Erro ao deletar board: " + ex.getMessage());
        }
    }

    public Optional<BoardDetailsDTO> showBoardDetails(final long id) {

        BoardDAO boardDAO = new BoardDAO(connection);
        BoardColumnDAO columnDAO = new BoardColumnDAO(connection);

        Optional<BoardEntity> boardEntity;

        try {
            boardEntity = boardDAO.findById(id);

            if(boardEntity.isPresent()) {
                BoardEntity entity = boardEntity.get();

                List<BoardColumnDTO> dtos = columnDAO.findByBoardIdWithDetails(entity.getId());

                BoardDetailsDTO dto = new BoardDetailsDTO(
                    entity.getId(), entity.getName(), dtos
                );

                return Optional.of(dto);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao mostrar board.");
        }

        return Optional.empty();
    }
}
