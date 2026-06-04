package com.uallace.ziplink_core.modules.auth;

import com.uallace.ziplink_core.modules.auth.dto.request.AuthLoginDTO;
import com.uallace.ziplink_core.modules.auth.dto.request.AuthRegisterDTO;
import com.uallace.ziplink_core.modules.auth.exceptions.InvalidCredentialsException;
import com.uallace.ziplink_core.modules.auth.exceptions.UsersEmailAlreadyRegisteredException;
import com.uallace.ziplink_core.modules.user.UserRepository;
import com.uallace.ziplink_core.modules.user.model.UserEntity;
import com.uallace.ziplink_core.modules.user.model.UserPrincipal;
import com.uallace.ziplink_core.modules.user.model.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public UserPrincipal login(AuthLoginDTO loginDTO) {
        try {
            var authenticationToken = new UsernamePasswordAuthenticationToken(loginDTO.email(), loginDTO.password());
            var authenticated = authenticationManager.authenticate(authenticationToken);
            return (UserPrincipal) authenticated.getPrincipal();
        } catch (AuthenticationException e) {
            throw new InvalidCredentialsException();
        }
    }

    public UserEntity register(AuthRegisterDTO registerDTO) {
        if(userRepository.existsByEmail(registerDTO.email()))
            throw new UsersEmailAlreadyRegisteredException(registerDTO.email());

        UserEntity user = UserEntity.builder()
                .name(registerDTO.name())
                .email(registerDTO.email())
                .password(passwordEncoder.encode(registerDTO.password()))
                .role(UserRole.USER)
                .build();

        return userRepository.save(user);
    }
}
