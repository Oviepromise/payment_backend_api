package com.payment_api.payment_backend_api.ratelimiter;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RateLimiterService {

    private final Map<String, RequestWindow> requestWindows = new ConcurrentHashMap<>();

    // Configuration: Max 5 requests per 60,000 milliseconds (1 minute)
    private final int maxRequests = 5;
    private final long timeWindowMillis = 60000;

    /**
     * Checks and consumes a request token for the given identifier.
     * This is the method your SecurityConfig is looking for.
     * @param identifier Usually the client's IP address or User ID
     * @return true if allowed, false if rate limit exceeded
     */
    public boolean consumeToken(String identifier) {
        long currentTime = System.currentTimeMillis();

        RequestWindow window = requestWindows.computeIfAbsent(identifier, k -> new RequestWindow(currentTime));

        // If the time window has passed, reset the counter and start time
        if (currentTime - window.startTime > timeWindowMillis) {
            window.startTime = currentTime;
            window.count.set(0);
        }

        // Increment the count and check if it's within the limit
        return window.count.incrementAndGet() <= maxRequests;
    }

    /**
     * Inner class to hold the state for a specific identifier
     */
    private static class RequestWindow {
        long startTime;
        AtomicInteger count = new AtomicInteger(0);

        RequestWindow(long startTime) {
            this.startTime = startTime;
        }
    }
}