package com.example.ppob.infrastructure.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.example.ppob.infrastructure.exception.PPOBCustomException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Slf4j
@Component
public class DatabaseConfig {

    private final DataSource dataSource;

    public DatabaseConfig(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @EventListener
    public void onApplicationReady(org.springframework.boot.context.event.ApplicationReadyEvent event)
            throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            boolean valid = connection.isValid(2); // timeout 2 detik
            if (valid) {
                System.out.println("✅ Database connection is alive.");
            } else {
                System.out.println("❌ Database connection is NOT valid.");
            }
        } catch (PPOBCustomException e) {
            throw new PPOBCustomException(500, e.getMessage());
        }
    }
}
