package com.lucas.crypto_portfolio.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateAssetRequest(
        @NotBlank(message = "O simbolo e obrigatorio")
        @Size(min = 2, max = 10, message = "O simbolo deve ter entre 2 e 10 caracteres")
        @Pattern(
                regexp = "^[A-Z0-9]+$",
                message = "O simbolo deve conter apenas letras maiusculas e numeros"
        )
        String symbol,

        @NotBlank(message = "O nome e obrigatorio")
        @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
        String name,

        @NotBlank(message = "O coinGeckoId e obrigatorio")
        @Size(min = 2, max = 100, message = "O coinGeckoId deve ter entre 2 e 100 caracteres")
        @Pattern(
                regexp = "^[a-z0-9-]+$",
                message = "O coinGeckoId deve conter apenas letras minusculas, numeros e hifen"
        )
        String coinGeckoId
) {
}
