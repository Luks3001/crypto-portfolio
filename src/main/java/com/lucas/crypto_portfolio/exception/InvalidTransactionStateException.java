package com.lucas.crypto_portfolio.exception;

public class InvalidTransactionStateException extends RuntimeException {

    public InvalidTransactionStateException(String symbol) {
        super("A operação deixaria o saldo do ativo " + symbol + " negativo.");
    }
}
