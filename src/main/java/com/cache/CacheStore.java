package com.cache;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.*;

@Component
public class CacheStore {

    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();

    public Object get(String key) {
        CacheEntry entry = cache.get(key);
        if (entry == null || entry.isExpired()) {
            cache.remove(key); // clean up expired entry
            return null;
        }
        return entry.data;
    }

    public void set(String key, Object data, long ttlSeconds) {
        cache.put(key, new CacheEntry(data, ttlSeconds));
    }

    private static class CacheEntry {
        Object data;
        long expiryTime;

        CacheEntry(Object data, long ttlSeconds) {
            this.data = data;
            this.expiryTime = Instant.now().getEpochSecond() + ttlSeconds;
        }

        boolean isExpired() {
            return Instant.now().getEpochSecond() > expiryTime;
        }
    }
}
