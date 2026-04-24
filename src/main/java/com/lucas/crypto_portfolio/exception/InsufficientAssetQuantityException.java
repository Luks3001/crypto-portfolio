package com.lucas.crypto_portfolio.exception;

public class InsufficientAssetQuantityException extends RuntimeException {
    public InsufficientAssetQuantityException(String symbol) {
        super("Quantidade insuficiente para vender o ativo: " + symbol);
    }
}
