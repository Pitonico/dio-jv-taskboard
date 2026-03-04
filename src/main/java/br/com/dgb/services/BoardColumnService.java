package br.com.dgb.services;

import br.com.dgb.daos.BoardColumnDAO;
import br.com.dgb.entities.BoardColumnEntity;
import br.com.dgb.exceptions.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

@RequiredArgsConstructor
public class BoardColumnService {
    private final Connection connection;

    public Optional<BoardColumnEntity> findById(final long id) {
        BoardColumnDAO boardColumnDAO = new BoardColumnDAO(connection);
        try {
            return boardColumnDAO.findById(id);
        } catch (SQLException e) {
            throw new EntityNotFoundException("A coluna de id %s não foi encontrado".formatted(id));
        }

    }
}
