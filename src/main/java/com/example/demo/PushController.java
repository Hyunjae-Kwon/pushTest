package com.example.demo;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RestController
@RequestMapping("/api/push")
@RequiredArgsConstructor
public class PushController {
    private final PushNotificationService pushService;
    private final SubscriptionStore store;

    @GetMapping("/vapidPublicKey")
    public Map<String, String> pub() {
        return Map.of("key", pushService.getVapidPublicKey());
    }

    @PostMapping(value="/subscribe", consumes=MediaType.APPLICATION_JSON_VALUE)
    public void subscribe(@RequestBody PushSubscriptionDTO dto, @RequestHeader(value="User-Agent", required=false) String ua) {
        // demo: single userId = 1L
        store.save(1L, dto, ua);
    }

    @PostMapping(value="/unsubscribe", consumes=MediaType.APPLICATION_JSON_VALUE)
    public void unsubscribe(@RequestBody Map<String, String> body) {
        var endpoint = body.get("endpoint");
        store.deactivate(endpoint);
    }

    @PostMapping("/test")
    public Map<String, String> test(@RequestParam(defaultValue="1") Long userId) {
        pushService.sendToUser(userId, new PushPayload("웹푸시 테스트", "동작 확인입니다.", "/"));
        return Map.of("status","ok");
    }
}
