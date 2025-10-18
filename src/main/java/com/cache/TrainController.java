package com.cache;

import org.springframework.beans.factory.annotation.*;
import org.springframework.data.redis.core.*;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/train-search")
public class TrainController {

    @Autowired
    private TrainService trainService;

    @Autowired
    private CacheStore cacheStore;

    @GetMapping
    public Map<String, Object> getWithCache(@RequestParam String from, @RequestParam String to) {
        String key = "search:" + from + ":" + to;

        Object cached = cacheStore.get(key);
        if (cached != null) {
            return Map.of(
                    "source", "cache",
                    "data", cached
            );
        }

        Map<String, Object> result = trainService.slowFetch(from, to);
        cacheStore.set(key, result, 60); // cache for 60 seconds

        return Map.of(
                "source", "slow_db",
                "data", result
        );
    }

    @GetMapping("/nocache")
    public Map<String, Object> getWithoutCache(@RequestParam String from, @RequestParam String to) {
        Map<String, Object> result = trainService.slowFetch(from, to);

        return Map.of(
                "source", "always_slow",
                "data", result
        );
    }
}
