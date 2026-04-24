package com.lucas.crypto_portfolio.dto.response;

import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        String type,
        Double quantity,
        Double price,
        LocalDateTime createdAt,
        Long userId,
        Long assetId,
        String assetSymbol
) {
}
