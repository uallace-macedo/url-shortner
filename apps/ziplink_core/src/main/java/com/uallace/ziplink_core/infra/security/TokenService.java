package com.uallace.ziplink_core.infra.security;

import com.uallace.ziplink_core.modules.user.model.UserPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TokenService {
    @Value("${spring.security.jwt-secret}")
    private String secret;

    public SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(UserPrincipal user) {
        Date now = new Date();
        Date expires = new Date(now.getTime() + (3600000 * 5));

        List<String> rolesStr = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        Map<String, Object> claims = new HashMap<>(Map.of(
                "id", user.getId(),
                "name", user.getName(),
                "roles", rolesStr
        ));

        System.out.println("key: " + getKey());
        System.out.println("user.email: " + user.getEmail());
        System.out.println("user.password: " + user.getPassword());
        System.out.println("claims: " + claims);

        try {
            return Jwts.builder()
                    .issuer("java-api")
                    .subject(user.getEmail())
                    .issuedAt(now)
                    .expiration(expires)
                    .claims(claims)
                    .signWith(getKey(), Jwts.SIG.HS256)
                    .compact();
        } catch (Exception e) {
            System.out.println("could not generate jwt: " + e);
            throw new RuntimeException(e);
        }
    }

    public Claims validateToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            System.out.println("Invalid token: " + e.getMessage());
            return null;
        }
    }
}
