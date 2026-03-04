package br.com.dgb.dto;

import br.com.dgb.enums.BoardColumnKindEnum;

public record BoardColumnInfoDTO(Long id, int order, BoardColumnKindEnum kind) {
}
