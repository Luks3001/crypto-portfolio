package com.lucas.crypto_portfolio.service;


import com.lucas.crypto_portfolio.dto.response.PortfolioAssetResponse;
import com.lucas.crypto_portfolio.entity.Transaction;
import com.lucas.crypto_portfolio.entity.User;
import com.lucas.crypto_portfolio.enums.TransactionType;
import com.lucas.crypto_portfolio.exception.UserNotFoundException;
import com.lucas.crypto_portfolio.repository.TransactionRepository;
import com.lucas.crypto_portfolio.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PortfolioService {
    private static final int MONEY_SCALE = 2;
    private static final int PERCENTAGE_SCALE = 2;
    private static final int QUANTITY_SCALE = 8;
    private static final int DIVISION_SCALE = 6;

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final CryptoPriceService cryptoPriceService;

    public List<PortfolioAssetResponse> getUserPortfolioByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));

        return getUserPortfolio(user.getId());
    }

    public List<PortfolioAssetResponse> getUserPortfolio(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        List<Transaction> transactions = transactionRepository.findByUserId(userId);

        Map<Long, AssetAggregation> assetMap = new HashMap<>();

        for (Transaction transaction : transactions) {
            Long assetId = transaction.getAsset().getId();

            assetMap.putIfAbsent(assetId, new AssetAggregation(
                    assetId,
                    transaction.getAsset().getSymbol(),
                    transaction.getAsset().getName(),
                    transaction.getAsset().getCoinGeckoId()
            ));

            AssetAggregation aggregation = assetMap.get(assetId);

            if (transaction.getType() == TransactionType.BUY) {
                aggregation.quantity += transaction.getQuantity();
                aggregation.totalBuyQuantity += transaction.getQuantity();
                aggregation.totalBuyCost += transaction.getQuantity() * transaction.getPrice();
            } else if (transaction.getType() == TransactionType.SELL) {
                aggregation.quantity -= transaction.getQuantity();
            }
        }

        List<PortfolioAssetResponse> response = new ArrayList<>();

        for (AssetAggregation aggregation : assetMap.values()) {
            if (aggregation.quantity > 0) {
                BigDecimal quantity = BigDecimal.valueOf(aggregation.quantity);
                BigDecimal totalBuyQuantity = BigDecimal.valueOf(aggregation.totalBuyQuantity);
                BigDecimal totalBuyCost = BigDecimal.valueOf(aggregation.totalBuyCost);
                BigDecimal averageBuyPrice = totalBuyQuantity.compareTo(BigDecimal.ZERO) > 0
                        ? totalBuyCost.divide(totalBuyQuantity, DIVISION_SCALE, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;
                BigDecimal currentPrice = BigDecimal.valueOf(
                        cryptoPriceService.getCurrentPriceInUsd(aggregation.symbol, aggregation.coinGeckoId)
                );

                BigDecimal investedValue = quantity.multiply(averageBuyPrice);
                BigDecimal currentValue = quantity.multiply(currentPrice);
                BigDecimal profitLoss = currentValue.subtract(investedValue);

                BigDecimal profitLossPercentage = BigDecimal.ZERO;
                if (investedValue.compareTo(BigDecimal.ZERO) > 0) {
                    profitLossPercentage = profitLoss
                            .divide(investedValue, DIVISION_SCALE, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100));
                }

                response.add(
                        new PortfolioAssetResponse(
                                aggregation.assetId,
                                aggregation.symbol,
                                aggregation.name,
                                roundValue(quantity, QUANTITY_SCALE),
                                roundValue(averageBuyPrice, MONEY_SCALE),
                                roundValue(currentPrice, MONEY_SCALE),
                                roundValue(investedValue, MONEY_SCALE),
                                roundValue(currentValue, MONEY_SCALE),
                                roundValue(profitLoss, MONEY_SCALE),
                                roundValue(profitLossPercentage, PERCENTAGE_SCALE)
                        )
                );
            }
        }

        return response;
    }

    private double roundValue(BigDecimal value, int scale) {
        return value.setScale(scale, RoundingMode.HALF_UP).doubleValue();
    }

    private static class AssetAggregation {
        private Long assetId;
        private String symbol;
        private String name;
        private String coinGeckoId;
        private double quantity;
        private double totalBuyQuantity;
        private double totalBuyCost;

        public AssetAggregation(Long assetId, String symbol, String name, String coinGeckoId) {
            this.assetId = assetId;
            this.symbol = symbol;
            this.name = name;
            this.coinGeckoId = coinGeckoId;
        }
    }
}

