
package com.example.ecommerce.shared.security;

import com.example.ecommerce.shared.security.dto.AuthResponseDTO;
import com.example.ecommerce.shared.security.dto.LoginRequestDTO;
import com.example.ecommerce.user.entity.UserEntity;
import com.example.ecommerce.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponseDTO login(LoginRequestDTO request) {

        UserEntity user = userService.getUserByEmail(request.getEmail());

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new BadCredentialsException("Account is disabled");
        }

        String token = jwtService.generateToken(
                user.getId(),
                user.getEmail(),
                user.getRole()
        );

        return new AuthResponseDTO(
                token,
                "Bearer",
                86400
        );
    }
}
