package br.com.dgb.migrations;

import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.jvm.JdbcConnection;
import liquibase.exception.LiquibaseException;
import liquibase.resource.ClassLoaderResourceAccessor;
import lombok.NoArgsConstructor;

import java.sql.Connection;

import static br.com.dgb.persistences.configs.ConnectionConfig.getConnection;
import static lombok.AccessLevel.PRIVATE;

@NoArgsConstructor(access = PRIVATE)
public final class MigrationStrategy {

    public static void executeMigration() {

        Connection connection = getConnection();

        try(
                JdbcConnection jdbcConnection = new JdbcConnection(connection);
                Liquibase liquibase = new Liquibase(
                "db/changelog/db.changelog-master.yml",
                new ClassLoaderResourceAccessor(),
                jdbcConnection
            )
        ) {
            liquibase.update(new Contexts(), new LabelExpression());
        } catch (LiquibaseException e) {
            throw new RuntimeException("Erro ao executar migration", e);
        }
    }
}
