package com.lucas.crypto_portfolio.dto.request;

import com.lucas.crypto_portfolio.enums.TransactionType;
import com.lucas.crypto_portfolio.validation.ValueOfEnum;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;

public record UpdateTransactionRequest(
        @Positive(message = "O assetId deve ser maior que zero")
        Long assetId,

        @ValueOfEnum(
                enumClass = TransactionType.class,
                ignoreCase = true,
                message = "O tipo deve ser BUY ou SELL"
        )
        String type,

        @DecimalMin(value = "0.00000001", message = "A quantidade deve ser maior que zero")
        Double quantity,

        @DecimalMin(value = "0.00000001", message = "O preço deve ser maior que zero")
        Double price
) {
}
