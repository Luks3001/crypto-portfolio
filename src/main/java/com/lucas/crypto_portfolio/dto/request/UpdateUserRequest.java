package com.lucas.crypto_portfolio.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
        String name,

        @Email(message = "O email deve ser válido")
        @Size(max = 255, message = "O email deve ter no máximo 255 caracteres")
        String email,

        @Size(min = 8, max = 100, message = "A senha deve ter entre 8 e 100 caracteres")
        String password
) {
}
