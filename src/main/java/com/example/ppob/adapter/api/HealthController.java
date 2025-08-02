package com.example.ppob.adapter.api;

import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.ppob.domain.dto.BaseResponse;
import com.example.ppob.domain.dto.health.HealthResponse;
import com.example.ppob.infrastructure.exception.PPOBCustomException;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Health Controller", description = "API untuk memeriksa kesehatan aplikasi")
public class HealthController {
    private final JedisConnectionFactory jedisConnectionFactory = new JedisConnectionFactory();
    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/health")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponse<HealthResponse>> healthCheck() throws SQLException {
        jedisConnectionFactory.start();
        HealthResponse healthResponse = new HealthResponse(checkConnectionDB(), checkConnection());
        return BaseResponse.success(healthResponse);
    }

    public String checkConnection() {
        try (RedisConnection connection = jedisConnectionFactory.getConnection()) {
            String pong = connection.ping();
            return pong;
        } catch (PPOBCustomException e) {
            return "❌ Redis connection failed: " + e.getMessage();
        }
    }

    public String checkConnectionDB() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            boolean valid = connection.isValid(2);
            String status = null;
            if (valid) {
                status = "✅ Database connection is alive";
            }
            return status;
        } catch (PPOBCustomException e) {
            return "❌ Database connection failed: " + e.getMessage();
        }
    }
}
