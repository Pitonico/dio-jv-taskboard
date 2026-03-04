package br.com.dgb.services;

import br.com.dgb.daos.BlockDAO;
import br.com.dgb.daos.CardDAO;
import br.com.dgb.dto.BoardColumnInfoDTO;
import br.com.dgb.dto.CardDetailsDTO;
import br.com.dgb.entities.CardEntity;
import br.com.dgb.exceptions.CardBlockedException;
import br.com.dgb.exceptions.CardFinishedException;
import br.com.dgb.exceptions.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static br.com.dgb.enums.BoardColumnKindEnum.CANCEL;
import static br.com.dgb.enums.BoardColumnKindEnum.FINAL;

@RequiredArgsConstructor
public class CardService {

    private final Connection connection;

    public CardDetailsDTO findById(final long cardId, final List<Long> boardColumnsIds)
    {
        try {
            var columnDAO = new CardDAO(connection);
            Optional<CardDetailsDTO> optional = columnDAO.findById(cardId);

            if (optional.isEmpty())
                throw new EntityNotFoundException("O card de id %s não foi encontrado".formatted(cardId));

            CardDetailsDTO card = optional.get();

            if (!boardColumnsIds.contains(card.columnId()))
                throw new IllegalStateException("O card informado pertence a outro board");

            return card;

        } catch (SQLException ex) {
            throw new RuntimeException("Erro ao buscar um card: " + ex.getMessage());
        }
    }

    public void insert(final CardEntity card) {

        try {
            var cardDAO = new CardDAO(connection);
            cardDAO.insert(card);
            connection.commit();
        } catch (SQLException ex) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                throw new RuntimeException("Erro ao fazer rollback: " + rollbackEx.getMessage());
            }
            throw new RuntimeException("Erro ao inserir um card: " + ex.getMessage());
        }
    }

    public void moveToNextColumn(
            final Long cardId,
            final List<BoardColumnInfoDTO> columnInfo){
        try{
            CardDAO dao = new CardDAO(connection);
            Optional<CardDetailsDTO> optional = dao.findById(cardId);
            CardDetailsDTO dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(cardId))
            );

            if (dto.blocked()){
                String message = "O card %s está bloqueado, é necesário desbloquea-lo para mover".formatted(cardId);
                throw new CardBlockedException(message);
            }

            BoardColumnInfoDTO currentColumn = columnInfo.stream()
                    .filter(bc -> bc.id().equals(dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card informado pertence a outro board"));

            if (currentColumn.kind().equals(FINAL)) throw new CardFinishedException("O card já foi finalizado");

            BoardColumnInfoDTO nextColumn = columnInfo.stream()
                    .filter(bc -> bc.order() == currentColumn.order() + 1)
                    .findFirst().orElseThrow(() -> new IllegalStateException("O card está cancelado"));

            dao.moveToColumn(nextColumn.id(), cardId);

            connection.commit();
        } catch (SQLException ex) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                throw new RuntimeException("Erro ao fazer rollback: " + rollbackEx.getMessage());
            }
            throw new RuntimeException("Erro ao mover card para a próxima coluna: " + ex.getMessage());
        }
    }

    public void cancel(final Long cardId,
                       final Long cancelColumnId ,
                       final List<BoardColumnInfoDTO> boardColumnsInfo) {
        try{
            var dao = new CardDAO(connection);
            var optional = dao.findById(cardId);
            var dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(cardId))
            );
            if (dto.blocked()){
                var message = "O card %s está bloqueado, é necesário desbloquea-lo para mover".formatted(cardId);
                throw new CardBlockedException(message);
            }
            var currentColumn = boardColumnsInfo.stream()
                    .filter(bc -> bc.id().equals(dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card informado pertence a outro board"));

            if (currentColumn.kind().equals(FINAL)){
                throw new CardFinishedException("O card já foi finalizado");
            }

            boardColumnsInfo.stream()
                    .filter(bc -> bc.order() == currentColumn.order() + 1)
                    .findFirst().orElseThrow(() -> new IllegalStateException("O card está cancelado"));
            dao.moveToColumn(cancelColumnId, cardId);

            connection.commit();
        } catch (SQLException ex) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                throw new RuntimeException("Erro ao fazer rollback: " + rollbackEx.getMessage());
            }
            throw new RuntimeException("Erro ao cancelar um card: " + ex.getMessage());
        }
    }

    public void block(final long cardId,
                      final String reason,
                      final List<BoardColumnInfoDTO> boardColumnsInfo) {
        try{
            var dao = new CardDAO(connection);
            var optional = dao.findById(cardId);
            var dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(cardId))
            );
            if (dto.blocked()){
                var message = "O card %s já está bloqueado".formatted(cardId);
                throw new CardBlockedException(message);
            }

            var currentColumn = boardColumnsInfo.stream()
                    .filter(bc -> bc.id().equals(dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card informado pertence a outro board"));

            if (currentColumn.kind().equals(FINAL) || currentColumn.kind().equals(CANCEL)){
                var message = "O card está em uma coluna do tipo %s e não pode ser bloqueado"
                        .formatted(currentColumn.kind());
                throw new IllegalStateException(message);
            }
            var blockDAO = new BlockDAO(connection);
            blockDAO.block(reason, cardId);
            connection.commit();
        } catch (SQLException ex) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                throw new RuntimeException("Erro ao fazer rollback: " + rollbackEx.getMessage());
            }
            throw new RuntimeException("Erro ao bloquear um card: " + ex.getMessage());
        }
    }

    public void unblock(final long cardId,
                        final String reason,
                        final List<Long> boardColumnsIds) {
        try{

            var dao = new CardDAO(connection);
            var optional = dao.findById(cardId);
            var dto = optional.orElseThrow(
                () -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(cardId))
            );

            boardColumnsIds.stream()
                    .filter(id -> id.equals(dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card informado pertence a outro board"));

            if (!dto.blocked()){
                var message = "O card %s não está bloqueado".formatted(cardId);
                throw new CardBlockedException(message);
            }

            var blockDAO = new BlockDAO(connection);
            blockDAO.unblock(reason, cardId);
            connection.commit();
        } catch (SQLException ex) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                throw new RuntimeException("Erro ao fazer rollback: " + rollbackEx.getMessage());
            }
            throw new RuntimeException("Erro ao desbloquear um card: " + ex.getMessage());
        }
    }
}
