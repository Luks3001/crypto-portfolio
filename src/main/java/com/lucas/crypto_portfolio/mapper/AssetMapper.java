package com.lucas.crypto_portfolio.mapper;

import com.lucas.crypto_portfolio.dto.request.CreateAssetRequest;
import com.lucas.crypto_portfolio.dto.request.UpdateAssetRequest;
import com.lucas.crypto_portfolio.dto.response.AssetResponse;
import com.lucas.crypto_portfolio.entity.Asset;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface AssetMapper {

    @Mapping(target = "id", ignore = true)
    Asset toEntity(CreateAssetRequest request);

    @Mapping(target = "id", ignore = true)
    Asset toEntity(UpdateAssetRequest request);

    AssetResponse toResponse(Asset asset);
}
