package br.com.dgb.entities;

import br.com.dgb.enums.BoardColumnKindEnum;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class BoardColumnEntity {
    private long id;
    private String name;
    private int order;
    private BoardColumnKindEnum kind;
    private BoardEntity boardEntity;
    private List<CardEntity> cardEntities = new ArrayList<>();
}
