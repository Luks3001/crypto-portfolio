package com.lucas.crypto_portfolio.exception;

public class AssetInUseException extends RuntimeException {

    public AssetInUseException(String symbol) {
        super("O ativo " + symbol + " possui transações vinculadas e não pode ser removido.");
    }
}
