package com.lucas.crypto_portfolio.mapper;

import com.lucas.crypto_portfolio.dto.request.CreateTransactionRequest;
import com.lucas.crypto_portfolio.dto.response.TransactionResponse;
import com.lucas.crypto_portfolio.entity.Transaction;
import com.lucas.crypto_portfolio.enums.TransactionType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface TransactionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "asset", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Transaction toEntity(CreateTransactionRequest request);

    @Mapping(target = "type", source = "type")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "assetId", source = "asset.id")
    @Mapping(target = "assetSymbol", source = "asset.symbol")
    TransactionResponse toResponse(Transaction transaction);

    default TransactionType map(String value) {
        if (value == null) return null;
        return TransactionType.valueOf(value.toUpperCase());
    }

    default String map(TransactionType value) {
        return value == null ? null : value.name();
    }
}
