package org.example.DBConfig;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.github.cdimascio.dotenv.Dotenv;

import javax.sql.DataSource;

public class DBConfig {
    private static HikariDataSource dataSource;

    public static DataSource getDataSource() {
        if (dataSource == null) {

            Dotenv dotenv = Dotenv.load();

            String host = dotenv.get("DB_HOST");
            String dbName = dotenv.get("DB_SCHEMA");

            if (host == null || dbName == null) {
                System.err.println("¡ERROR! No se encontraron las variables de entorno DB_HOST o DB_SCHEMA.");
                System.err.println("Asegúrate de que el archivo .env está en la ubicación correcta.");
                throw new RuntimeException("Faltan variables de entorno en .env");
            }
            String jdbcUrl = String.format("jdbc:mysql://%s:3306/%s?useSSL=true&requireSSL=true", host, dbName);

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(jdbcUrl);
            config.setUsername(dotenv.get("DB_USER"));
            config.setPassword(dotenv.get("DB_PASS"));
            config.setDriverClassName("com.mysql.cj.jdbc.Driver");
            dataSource = new HikariDataSource(config);
        }
        return dataSource;
    }
}