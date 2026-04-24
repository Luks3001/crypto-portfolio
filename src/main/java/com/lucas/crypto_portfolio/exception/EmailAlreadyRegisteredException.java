package com.lucas.crypto_portfolio.exception;

public class EmailAlreadyRegisteredException extends RuntimeException {
    public EmailAlreadyRegisteredException(String email) {
        super("Email já cadastrado: " + email);
    }
}
