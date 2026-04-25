package com.lucas.crypto_portfolio.dto.response;

public record AssetResponse(
        Long id,
        String symbol,
        String name,
        String coinGeckoId
) {
}
