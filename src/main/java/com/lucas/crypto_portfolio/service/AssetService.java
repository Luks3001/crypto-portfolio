package com.lucas.crypto_portfolio.service;


import com.lucas.crypto_portfolio.entity.Asset;
import com.lucas.crypto_portfolio.exception.AssetAlreadyExistsException;
import com.lucas.crypto_portfolio.exception.AssetInUseException;
import com.lucas.crypto_portfolio.exception.AssetNotFoundException;
import com.lucas.crypto_portfolio.repository.AssetRepository;
import com.lucas.crypto_portfolio.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AssetService {
    private final AssetRepository assetRepository;
    private final TransactionRepository transactionRepository;

    public Asset createAsset(Asset asset) {
         assetRepository.findBySymbol(asset.getSymbol())
                 .ifPresent(existing -> {
                     throw new AssetAlreadyExistsException(asset.getSymbol());
                 });
         return assetRepository.save(asset);
    }

    public Asset updateAsset(Long id, Asset asset) {
        Asset existingAsset = assetRepository.findById(id)
                .orElseThrow(() -> new AssetNotFoundException(id));

        if (asset.getSymbol() != null && !asset.getSymbol().equalsIgnoreCase(existingAsset.getSymbol())) {
            assetRepository.findBySymbol(asset.getSymbol())
                    .filter(foundAsset -> !foundAsset.getId().equals(existingAsset.getId()))
                    .ifPresent(foundAsset -> {
                        throw new AssetAlreadyExistsException(asset.getSymbol());
                    });
            existingAsset.setSymbol(asset.getSymbol());
        }

        if (asset.getName() != null) {
            existingAsset.setName(asset.getName());
        }

        return assetRepository.save(existingAsset);
    }

    public void deleteAsset(Long id) {
        Asset asset = assetRepository.findById(id)
                .orElseThrow(() -> new AssetNotFoundException(id));

        if (transactionRepository.existsByAssetId(id)) {
            throw new AssetInUseException(asset.getSymbol());
        }

        assetRepository.delete(asset);
    }
}
