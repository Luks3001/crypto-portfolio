package com.lucas.crypto_portfolio.service;

import com.lucas.crypto_portfolio.dto.request.LoginRequest;
import com.lucas.crypto_portfolio.dto.request.RegisterRequest;
import com.lucas.crypto_portfolio.dto.response.AuthResponse;
import com.lucas.crypto_portfolio.dto.response.UserResponse;
import com.lucas.crypto_portfolio.entity.User;
import com.lucas.crypto_portfolio.exception.EmailAlreadyRegisteredException;
import com.lucas.crypto_portfolio.mapper.UserMapper;
import com.lucas.crypto_portfolio.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    public UserResponse register(RegisterRequest request) {
        userRepository.findByEmail(request.email())
                .ifPresent(existingUser -> {
                    throw new EmailAlreadyRegisteredException(request.email());
                });

        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .build();

        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Email ou senha inválidos"));

        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(AuthorityUtils.NO_AUTHORITIES)
                .build();

        String token = jwtService.generateToken(userDetails);
        UserResponse userResponse = userMapper.toResponse(user);
        return new AuthResponse(token, userResponse);
    }
}
