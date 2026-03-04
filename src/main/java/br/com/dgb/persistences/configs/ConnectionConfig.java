package br.com.dgb.persistences.configs;
import lombok.NoArgsConstructor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static lombok.AccessLevel.PRIVATE;

@NoArgsConstructor(access = PRIVATE)
public final class ConnectionConfig {

    public static Connection getConnection() {
        try {
            Connection connection = DriverManager
                .getConnection("jdbc:mysql://localhost/taskboard", "board", "board");
            connection.setAutoCommit(false);
            return connection;
        } catch (SQLException e) {
            throw new RuntimeException("Error ao conectar ao banco de dados", e);
        }
    }
}
