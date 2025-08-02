package com.example.ppob.infrastructure.redis;

import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.stereotype.Repository;

@Repository
public class RedisRepository {
    private final RedisTemplate<String, Object> redisTemplate = new RedisTemplate<String, Object>();

    // Simpan data tanpa expiry
    public void saveData(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    // Simpan data dengan expiry (misalnya 10 menit)
    public void saveDataWithExpiry(String key, Object value, long time, TimeUnit unit) {
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        redisTemplate.setKeySerializer(stringSerializer);
        redisTemplate.setValueSerializer(stringSerializer);
        redisTemplate.opsForValue().set(key, value, time, unit);
    }

    // Ambil data
    public Object getData(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    // Hapus data
    public void deleteData(String key) {
        redisTemplate.delete(key);
    }
}
