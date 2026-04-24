package com.lucas.crypto_portfolio.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateAssetRequest(
        @NotBlank(message = "O símbolo é obrigatório")
        @Size(min = 2, max = 10, message = "O símbolo deve ter entre 2 e 10 caracteres")
        @Pattern(
                regexp = "^[A-Z0-9]+$",
                message = "O símbolo deve conter apenas letras maiúsculas e números"
        )
        String symbol,

        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
        String name
) {
}
