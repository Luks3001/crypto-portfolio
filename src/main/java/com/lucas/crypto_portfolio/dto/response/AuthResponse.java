package com.lucas.crypto_portfolio.dto.response;

public record AuthResponse(
        String token,
        UserResponse user
) {
}
