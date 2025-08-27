package com.mathvideoplatform.course.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;

@Component
public class JwtUtils {

    private final String secret = "thisisaverylongandstrongsecretkeyforjwttokenforthisprojectwhichisssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssss512bits";

    // ✅ Key को सही तरीके से बनाने के लिए यह प्राइवेट मेथड जोड़ें
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // ✅ Claims को निकालने के लिए यह पब्लिक मेथड जोड़ें
    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
    // ✅ Validate token मेथड को अपडेट करें
    public boolean validateToken(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ✅ Extract email मेथड को अपडेट करें
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    // ✅ Extract role मेथड को अपडेट करें
    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }
}

