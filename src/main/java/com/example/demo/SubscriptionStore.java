package com.example.demo;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// Minimal in-memory store for demo. Replace with JPA/MySQL in real app.
@Component
public class SubscriptionStore {
    private final Map<Long, List<Sub>> byUser = new ConcurrentHashMap<>();
    private final Map<String, Sub> byEndpoint = new ConcurrentHashMap<>();

    public record Sub(Long userId, String endpoint, String p256dh, String auth, String ua, boolean active) {}

    public void save(Long userId, PushSubscriptionDTO dto, String ua) {
        Sub s = new Sub(userId, dto.endpoint(), dto.keys().p256dh(), dto.keys().auth(), ua, true);
        byEndpoint.put(dto.endpoint(), s);
        byUser.computeIfAbsent(userId, k -> Collections.synchronizedList(new ArrayList<>())).removeIf(x -> x.endpoint.equals(dto.endpoint()));
        byUser.get(userId).add(s);
    }

    public void deactivate(String endpoint) {
        var s = byEndpoint.get(endpoint);
        if (s != null) {
            var s2 = new Sub(s.userId, s.endpoint, s.p256dh, s.auth, s.ua, false);
            byEndpoint.put(endpoint, s2);
            var list = byUser.get(s.userId);
            if (list != null) {
                list.removeIf(x -> x.endpoint.equals(endpoint));
                list.add(s2);
            }
        }
    }

    public List<Sub> subsOf(Long userId) {
        return byUser.getOrDefault(userId, List.of());
    }
}
