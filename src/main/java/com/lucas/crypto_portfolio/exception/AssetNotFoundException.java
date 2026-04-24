package com.lucas.crypto_portfolio.exception;

public class AssetNotFoundException extends RuntimeException {

    public AssetNotFoundException(Long id) {
        super("Ativo não encontrado com id: " + id);
    }
}
