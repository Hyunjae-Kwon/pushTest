package com.example.demo;

public record PushSubscriptionDTO(String endpoint, Keys keys) {
  public static record Keys(String p256dh, String auth) {}
}
