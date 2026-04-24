package com.lucas.crypto_portfolio.dto.request;

import com.lucas.crypto_portfolio.enums.TransactionType;
import com.lucas.crypto_portfolio.validation.ValueOfEnum;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateTransactionRequest(
        @NotBlank(message = "O tipo é obrigatório")
        @ValueOfEnum(
                enumClass = TransactionType.class,
                ignoreCase = true,
                message = "O tipo deve ser BUY ou SELL"
        )
        String type,

        @NotNull(message = "A quantidade é obrigatória")
        @DecimalMin(value = "0.00000001", message = "A quantidade deve ser maior que zero")
        Double quantity,

        @NotNull(message = "O preço é obrigatório")
        @DecimalMin(value = "0.00000001", message = "O preço deve ser maior que zero")
        Double price
) {
}
