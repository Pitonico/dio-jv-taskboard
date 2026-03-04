package br.com.dgb.entities;

import lombok.Data;

import java.util.List;
import java.util.function.Predicate;

import static br.com.dgb.enums.BoardColumnKindEnum.CANCEL;
import static br.com.dgb.enums.BoardColumnKindEnum.INITIAL;

@Data
public class BoardEntity {
    private long id;
    private String name;
    private List<BoardColumnEntity> columns;

    public BoardColumnEntity getInitialColumn(){
        return getFilteredColumn(bc -> bc.getKind().equals(INITIAL));
    }

    public BoardColumnEntity getCancelColumn(){
        return getFilteredColumn(bc -> bc.getKind().equals(CANCEL));
    }

    private BoardColumnEntity getFilteredColumn(Predicate<BoardColumnEntity> filter){
        return getColumns().stream()
                .filter(filter)
                .findFirst().orElseThrow();
    }
}
