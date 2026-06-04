package com.uallace.ziplink_core.infra.security;

import com.uallace.ziplink_core.modules.user.UserRepository;
import com.uallace.ziplink_core.modules.user.model.UserEntity;
import com.uallace.ziplink_core.modules.user.model.UserPrincipal;
import com.uallace.ziplink_core.modules.user.model.UserRole;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SecurityFilter extends OncePerRequestFilter {
    @Value("${spring.security.jwt-cookie-name}")
    private String cookieName;

    private final TokenService tokenService;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = getToken(request);

        if(token != null) {
            Claims claims = tokenService.validateToken(token);

            if(claims != null) {
                String subject = claims.getSubject();
                List<?> roles = claims.get("roles", List.class);

                List<SimpleGrantedAuthority> authorities = Collections.emptyList();
                if(roles != null) {
                    authorities = roles.stream()
                            .map(role -> new SimpleGrantedAuthority(String.valueOf(role)))
                            .toList();
                }

                UserPrincipal principal = UserPrincipal.builder()
                        .id(UUID.fromString(claims.get("id", String.class)))
                        .email(subject)
                        .name(claims.get("name", String.class))
                        .role(UserRole.fromSimpleGrantedAuthority(authorities))
                        .build();

                var authentication = new UsernamePasswordAuthenticationToken(principal, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }

    private String getToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();

        if(cookies != null) {
            for(Cookie cookie : cookies) {
                if(cookieName.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        return null;
    }
}
