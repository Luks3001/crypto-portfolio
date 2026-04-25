package com.lucas.crypto_portfolio.dto.response;

public record PortfolioAssetResponse(
        Long assetId,
        String symbol,
        String name,
        Double quantity,
        Double averageBuyPrice,
        Double currentPrice,
        Double investedValue,
        Double currentValue,
        Double profitLoss,
        Double profitLossPercentage
) {
}
