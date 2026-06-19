package com.payment.wallet.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.*;

@Component
public class JwtUtil {

    private final Key key;

    public JwtUtil(@Value("${jwt.secret}") String secret) {
        if (secret == null || secret.isBlank()) throw new IllegalStateException("JWT secret not configured");
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    public Jws<Claims> parseClaims(String token) {
        try {
            // Use reflection-only strategy to support multiple jjwt versions at runtime.
            try {
                java.lang.reflect.Method parserBuilderMethod = Jwts.class.getMethod("parserBuilder");
                Object parserBuilder = parserBuilderMethod.invoke(null);
                java.lang.reflect.Method setSigningKey = parserBuilder.getClass().getMethod("setSigningKey", Key.class);
                Object jwtParserBuilder = setSigningKey.invoke(parserBuilder, key);
                // jwtParserBuilder may be a builder; try build()
                Object jwtParser;
                try {
                    java.lang.reflect.Method build = jwtParserBuilder.getClass().getMethod("build");
                    jwtParser = build.invoke(jwtParserBuilder);
                } catch (NoSuchMethodException nsme) {
                    jwtParser = jwtParserBuilder;
                }
                java.lang.reflect.Method parseClaimsJws;
                try {
                    parseClaimsJws = jwtParser.getClass().getMethod("parseClaimsJws", CharSequence.class);
                } catch (NoSuchMethodException exMethod) {
                    parseClaimsJws = jwtParser.getClass().getMethod("parseClaimsJws", String.class);
                }
                @SuppressWarnings("unchecked")
                Jws<Claims> claims = (Jws<Claims>) parseClaimsJws.invoke(jwtParser, token);
                return claims;
            } catch (NoSuchMethodException e) {
                // parserBuilder not available; try older parser() API
                java.lang.reflect.Method parserMethod = Jwts.class.getMethod("parser");
                Object parser = parserMethod.invoke(null);
                java.lang.reflect.Method setSigningKey = parser.getClass().getMethod("setSigningKey", Key.class);
                Object jwtParser = setSigningKey.invoke(parser, key);
                try {
                    java.lang.reflect.Method parseClaimsJws;
                    try {
                        parseClaimsJws = jwtParser.getClass().getMethod("parseClaimsJws", CharSequence.class);
                    } catch (NoSuchMethodException exMethod) {
                        parseClaimsJws = jwtParser.getClass().getMethod("parseClaimsJws", String.class);
                    }
                    @SuppressWarnings("unchecked")
                    Jws<Claims> claims = (Jws<Claims>) parseClaimsJws.invoke(jwtParser, token);
                    return claims;
                } catch (NoSuchMethodException nsme) {
                    java.lang.reflect.Method buildMethod = jwtParser.getClass().getMethod("build");
                    Object builtParser = buildMethod.invoke(jwtParser);
                    java.lang.reflect.Method parseClaimsJws2;
                    try {
                        parseClaimsJws2 = builtParser.getClass().getMethod("parseClaimsJws", CharSequence.class);
                    } catch (NoSuchMethodException exMethod) {
                        parseClaimsJws2 = builtParser.getClass().getMethod("parseClaimsJws", String.class);
                    }
                    @SuppressWarnings("unchecked")
                    Jws<Claims> claims = (Jws<Claims>) parseClaimsJws2.invoke(builtParser, token);
                    return claims;
                }
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public String getUserId(String token) {
        Claims claims = parseClaims(token).getBody();
        return claims.getSubject();
    }

    @SuppressWarnings("unchecked")
    public List<String> getRoles(String token) {
        Claims claims = parseClaims(token).getBody();
        Object roles = claims.get("roles");
        if (roles instanceof List) {
            return (List<String>) roles;
        }
        if (roles instanceof String) {
            String s = (String) roles;
            return Arrays.asList(s.split(","));
        }
        return Collections.emptyList();
    }

    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }
}
