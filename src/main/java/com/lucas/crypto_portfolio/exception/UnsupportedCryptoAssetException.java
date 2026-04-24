package com.lucas.crypto_portfolio.exception;

public class UnsupportedCryptoAssetException extends RuntimeException {

    public UnsupportedCryptoAssetException(String symbol) {
        super("O ativo cripto informado não é suportado para consulta de preço: " + symbol);
    }
}
