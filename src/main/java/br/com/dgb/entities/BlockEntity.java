package br.com.dgb.entities;

import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class BlockEntity {
    private long id;
    private String description;
    private OffsetDateTime blocked_at;
    private String block_reason;
    private OffsetDateTime unblocked_at;
    private String unblock_reason;
}
