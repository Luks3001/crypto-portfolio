package com.lucas.crypto_portfolio.exception;

public class TransactionNotFoundException extends RuntimeException {

    public TransactionNotFoundException(Long id) {
        super("Transação com id " + id + " não encontrada.");
    }
}
