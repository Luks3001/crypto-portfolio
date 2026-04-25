package com.lucas.crypto_portfolio.service;

import com.lucas.crypto_portfolio.exception.CryptoPriceUnavailableException;
import com.lucas.crypto_portfolio.exception.UnsupportedCryptoAssetException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CryptoPriceService {

    private static final Logger log = LoggerFactory.getLogger(CryptoPriceService.class);

    private static final Map<String, String> SYMBOL_TO_COINGECKO_ID = Map.of(
            "BTC", "bitcoin",
            "ETH", "ethereum",
            "SOL", "solana",
            "XRP", "ripple",
            "BNB", "binancecoin",
            "ADA", "cardano"
    );

    private static final ParameterizedTypeReference<Map<String, Map<String, Double>>> PRICE_RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {
            };

    private final RestClient.Builder restClientBuilder;

    @Value("${crypto.price.coingecko.base-url:https://api.coingecko.com/api/v3}")
    private String coinGeckoBaseUrl;

    @Cacheable(value = "cryptoPrices", key = "#symbol.toUpperCase() + ':' + (#coinGeckoId == null ? '' : #coinGeckoId.toLowerCase())")
    public Double getCurrentPriceInUsd(String symbol, String coinGeckoId) {
        String normalizedSymbol = normalizeSymbol(symbol);
        String resolvedCoinGeckoId = resolveCoinGeckoId(normalizedSymbol, coinGeckoId);

        try {
            log.info("Buscando preco na API externa para: {}", normalizedSymbol);

            RestClient restClient = restClientBuilder
                    .baseUrl(coinGeckoBaseUrl)
                    .build();

            Map<String, Map<String, Double>> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/simple/price")
                            .queryParam("ids", resolvedCoinGeckoId)
                            .queryParam("vs_currencies", "usd")
                            .build())
                    .retrieve()
                    .body(PRICE_RESPONSE_TYPE);

            if (response == null || !response.containsKey(resolvedCoinGeckoId)) {
                throw new CryptoPriceUnavailableException(normalizedSymbol);
            }

            Double currentPrice = response.get(resolvedCoinGeckoId).get("usd");
            if (currentPrice == null) {
                throw new CryptoPriceUnavailableException(normalizedSymbol);
            }

            return currentPrice;
        } catch (RestClientException exception) {
            throw new CryptoPriceUnavailableException(normalizedSymbol, exception);
        }
    }

    private String resolveCoinGeckoId(String symbol, String coinGeckoId) {
        if (coinGeckoId != null && !coinGeckoId.isBlank()) {
            return normalizeCoinGeckoId(coinGeckoId);
        }

        String fallbackCoinGeckoId = SYMBOL_TO_COINGECKO_ID.get(symbol);
        if (fallbackCoinGeckoId == null) {
            throw new UnsupportedCryptoAssetException(symbol);
        }
        return fallbackCoinGeckoId;
    }

    private String normalizeSymbol(String symbol) {
        if (symbol == null || symbol.isBlank()) {
            throw new UnsupportedCryptoAssetException(symbol);
        }
        return symbol.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeCoinGeckoId(String coinGeckoId) {
        return coinGeckoId.trim().toLowerCase(Locale.ROOT);
    }
}
