package com.lucas.crypto_portfolio.service;

import com.lucas.crypto_portfolio.dto.request.UpdateUserRequest;
import com.lucas.crypto_portfolio.dto.response.AuthResponse;
import com.lucas.crypto_portfolio.dto.response.UserResponse;
import com.lucas.crypto_portfolio.entity.User;
import com.lucas.crypto_portfolio.exception.EmailAlreadyRegisteredException;
import com.lucas.crypto_portfolio.exception.UserNotFoundException;
import com.lucas.crypto_portfolio.mapper.UserMapper;
import com.lucas.crypto_portfolio.repository.TransactionRepository;
import com.lucas.crypto_portfolio.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Transactional
    public AuthResponse updateCurrentUser(String currentEmail, UpdateUserRequest request) {
        User user = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new UserNotFoundException(currentEmail));

        if (request.email() != null && !request.email().equalsIgnoreCase(user.getEmail())) {
            userRepository.findByEmail(request.email())
                    .filter(existingUser -> !existingUser.getId().equals(user.getId()))
                    .ifPresent(existingUser -> {
                        throw new EmailAlreadyRegisteredException(request.email());
                    });
            user.setEmail(request.email());
        }

        if (request.name() != null) {
            user.setName(request.name());
        }

        if (request.password() != null) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }

        User savedUser = userRepository.save(user);
        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(savedUser.getEmail())
                .password(savedUser.getPassword())
                .authorities(AuthorityUtils.NO_AUTHORITIES)
                .build();

        String token = jwtService.generateToken(userDetails);
        UserResponse userResponse = userMapper.toResponse(savedUser);
        return new AuthResponse(token, userResponse);
    }

    @Transactional
    public void deleteCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));

        transactionRepository.deleteByUserId(user.getId());
        userRepository.delete(user);
    }
}
