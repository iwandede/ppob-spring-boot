package com.example.ppob.domain.dto.health;

public class HealthResponse {
    private String database;
    private String redis;

    public HealthResponse(String database, String redis) {
        this.database = database;
        this.redis = redis;
    }

    public String getDatabase() {
        return database;
    }

    public void setDatabase(String database) {
        this.database = database;
    }

    public String getRedis() {
        return redis;
    }

    public void setRedis(String redis) {
        this.redis = redis;
    }
}
