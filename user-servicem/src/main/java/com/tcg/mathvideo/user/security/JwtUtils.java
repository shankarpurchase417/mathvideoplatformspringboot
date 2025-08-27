package com.tcg.mathvideo.user.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys; // 👈 नया इम्पोर्ट
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key; // 👈 नया इम्पोर्ट
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtils {

    private final String secret = "thisisaverylongandstrongsecretkeyforjwttokenforthisprojectwhichisssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssss512bits";
    private final long expiration = 86400000; // 24 hours

    // ✅ Key को सही तरीके से बनाने के लिए यह प्राइवेट मेथड जोड़ें
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // ✅ Token generate करने के तरीके को अपडेट करें
    public String generateToken(String email, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(email)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey()) // 👈 यहाँ मुख्य बदलाव किया गया है
                .compact();
    }

    // (बाकी के मेथड्स को भी अपडेट कर दें ताकि सभी सर्विसेज़ में कोड एक जैसा रहे)
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String extractEmail(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public String extractRole(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .get("role", String.class);
    }
}


