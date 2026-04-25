package com.lucas.crypto_portfolio.service;


import com.lucas.crypto_portfolio.entity.Asset;
import com.lucas.crypto_portfolio.exception.AssetAlreadyExistsException;
import com.lucas.crypto_portfolio.exception.AssetInUseException;
import com.lucas.crypto_portfolio.exception.AssetNotFoundException;
import com.lucas.crypto_portfolio.repository.AssetRepository;
import com.lucas.crypto_portfolio.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AssetService {
    private final AssetRepository assetRepository;
    private final TransactionRepository transactionRepository;

    public List<Asset> getAllAssets() {
        return assetRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Asset::getSymbol, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Asset createAsset(Asset asset) {
         asset.setSymbol(normalizeSymbol(asset.getSymbol()));
         asset.setCoinGeckoId(normalizeCoinGeckoId(asset.getCoinGeckoId()));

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
            String normalizedSymbol = normalizeSymbol(asset.getSymbol());

            assetRepository.findBySymbol(normalizedSymbol)
                    .filter(foundAsset -> !foundAsset.getId().equals(existingAsset.getId()))
                    .ifPresent(foundAsset -> {
                        throw new AssetAlreadyExistsException(normalizedSymbol);
                    });
            existingAsset.setSymbol(normalizedSymbol);
        }

        if (asset.getName() != null) {
            existingAsset.setName(asset.getName());
        }

        if (asset.getCoinGeckoId() != null) {
            existingAsset.setCoinGeckoId(normalizeCoinGeckoId(asset.getCoinGeckoId()));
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

    private String normalizeSymbol(String symbol) {
        return symbol == null ? null : symbol.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeCoinGeckoId(String coinGeckoId) {
        return coinGeckoId == null ? null : coinGeckoId.trim().toLowerCase(Locale.ROOT);
    }
}
