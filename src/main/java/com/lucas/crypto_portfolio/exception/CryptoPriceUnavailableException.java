package com.lucas.crypto_portfolio.exception;

public class CryptoPriceUnavailableException extends RuntimeException {

    public CryptoPriceUnavailableException(String symbol) {
        super("Não foi possível obter o preço atual do ativo: " + symbol);
    }

    public CryptoPriceUnavailableException(String symbol, Throwable cause) {
        super("Não foi possível obter o preço atual do ativo: " + symbol, cause);
    }
}
