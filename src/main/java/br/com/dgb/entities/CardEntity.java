package br.com.dgb.entities;

import lombok.Data;

@Data
public class CardEntity {
    private long id;
    private String title;
    private String description;
    private BoardColumnEntity column;
}
