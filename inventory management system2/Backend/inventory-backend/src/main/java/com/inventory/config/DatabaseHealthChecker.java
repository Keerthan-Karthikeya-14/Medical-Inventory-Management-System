package com.inventory.config;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DatabaseHealthChecker implements ApplicationRunner {

    private final DataSource dataSource;
    private final Logger logger = LoggerFactory.getLogger(DatabaseHealthChecker.class);

    public DatabaseHealthChecker(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1");
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                logger.info("MySQL Connected Successfully (test query returned {})", rs.getInt(1));
            } else {
                logger.warn("MySQL connection test succeeded but returned no rows");
            }

            // Log current database/catalog for verification
            try {
                String catalog = conn.getCatalog();
                logger.info("Connected to database/catalog: {}", catalog);
            } catch (SQLException e) {
                logger.warn("Unable to read catalog: {}", e.getMessage());
            }

        } catch (SQLException e) {
            logger.error("MySQL connection test failed: {}", e.getMessage(), e);
            throw e;
        }
    }
}
