package com.example.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import nl.martijndwars.webpush.Notification;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class PushNotificationService {
    private final SubscriptionStore store;
    @Value("${vapid.public}") String vapidPublic;
    @Value("${vapid.private}") String vapidPrivate;
    @Value("${vapid.subject}") String vapidSubject;

    public String getVapidPublicKey() { return vapidPublic; }

    public void sendToUser(Long userId, PushPayload payload) {
        var subs = store.subsOf(userId);
        for (var s : subs) {
            if (s.active()) {
                try {
                    sendRaw(s, payload);
                } catch (Exception e) {
                    store.deactivate(s.endpoint());
                }
            }
        }
    }

    private void sendRaw(SubscriptionStore.Sub s, PushPayload payload) throws Exception {
        var json = new ObjectMapper().writeValueAsString(payload);
        var notification = new Notification(s.endpoint(), s.p256dh(), s.auth(),
            json.getBytes(StandardCharsets.UTF_8));

        // 외부 라이브러리 PushService 사용 → 여기서만 풀네임으로 적어주기
        var ps = new nl.martijndwars.webpush.PushService();
        ps.setSubject(vapidSubject);
        ps.setPublicKey(vapidPublic);
        ps.setPrivateKey(vapidPrivate);
        ps.send(notification);
    }
}
