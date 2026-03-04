package br.com.dgb.enums;

import java.util.stream.Stream;

public enum BoardColumnKindEnum {
    INITIAL, FINAL, CANCEL, PENDING;

    public static BoardColumnKindEnum findEnumByName(final String name) {
        return Stream
                .of(BoardColumnKindEnum.values())
                .filter(e -> e.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Nenhum tipo de colune com o nome " + name));

    }
}
