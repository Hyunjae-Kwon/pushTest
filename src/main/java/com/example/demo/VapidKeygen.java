package com.example.demo;

import java.security.*;
import java.security.spec.ECGenParameterSpec;
import java.util.Base64;

public class VapidKeygen {
    public static void main(String[] args) throws Exception {
        ECGenParameterSpec ecSpec = new ECGenParameterSpec("secp256r1");
        KeyPairGenerator g = KeyPairGenerator.getInstance("EC");
        g.initialize(ecSpec, new SecureRandom());
        KeyPair kp = g.generateKeyPair();
        var pub = Base64.getUrlEncoder().withoutPadding().encodeToString(kp.getPublic().getEncoded());
        var pri = Base64.getUrlEncoder().withoutPadding().encodeToString(kp.getPrivate().getEncoded());
        System.out.println("NOTE: Some libraries expect raw uncompressed EC public key, not X.509. Use web-push 'vapid' util if needed.");
        System.out.println("PUBLIC (X509-encoded, base64url): " + pub);
        System.out.println("PRIVATE (PKCS#8, base64url): " + pri);
        System.out.println("SUBJECT (use mailto:kwonfelix93@gmail.com)");
    }
}
