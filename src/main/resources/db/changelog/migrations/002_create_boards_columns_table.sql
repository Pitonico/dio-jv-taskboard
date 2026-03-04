-- liquibase formatted sql
-- changeset diogo:002
-- comment create boards columns table

CREATE TABLE BOARDS_COLUMNS(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    `order` INT NOT NULL,
    kind VARCHAR(10) NOT NULL,
    board_id BIGINT NOT NULL,
    CONSTRAINT fk_boards__boards_columns FOREIGN KEY (board_id) REFERENCES BOARDS(id) ON DELETE CASCADE,
    CONSTRAINT uk_order_id UNIQUE KEY unique_board_id__order(board_id, `order`)
) ENGINE=InnoDB;

-- rollback DROP TABLE BOARDS_COLUMNS