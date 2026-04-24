package com.lucas.crypto_portfolio.exception;

public class AssetAlreadyExistsException extends RuntimeException {
    public AssetAlreadyExistsException(String symbol) {
        super("Ativo já existe com o símbolo: " + symbol);
    }
}
