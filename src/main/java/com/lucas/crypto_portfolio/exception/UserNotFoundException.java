package com.lucas.crypto_portfolio.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(Long id) {
        super("Usuário não encontrado com id: " + id);
    }

    public UserNotFoundException(String email) {
        super("Usuário não encontrado com email: " + email);
    }
}
