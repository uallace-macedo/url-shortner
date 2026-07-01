package com.uallace.ziplink_core.modules.auth;

import com.uallace.ziplink_core.infra.security.TokenService;
import com.uallace.ziplink_core.modules.auth.dto.request.AuthLoginDTO;
import com.uallace.ziplink_core.modules.auth.dto.request.AuthRegisterDTO;
import com.uallace.ziplink_core.modules.user.mapper.UserMapper;
import com.uallace.ziplink_core.modules.user.model.UserEntity;
import com.uallace.ziplink_core.modules.user.model.UserPrincipal;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    @Value("${spring.security.jwt-cookie-name}")
    private String cookieName;

    private final AuthService authService;
    private final TokenService tokenService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody AuthRegisterDTO registerDTO) {
        UserEntity user = authService.register(registerDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(UserMapper.INSTANCE.userEntityToDTO(user));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthLoginDTO loginDTO, HttpServletResponse response) {
        UserPrincipal user = authService.login(loginDTO);
        String token = tokenService.generateToken(user);

        Cookie cookie = new Cookie(cookieName, token);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 5);

        response.addCookie(cookie);
        return ResponseEntity.status(HttpStatus.OK)
            .body(UserMapper.INSTANCE.userPrincipalToDTO(user));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        Cookie cookie = new Cookie(cookieName, "");
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(0);

        response.addCookie(cookie);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
