package com.lucas.crypto_portfolio.repository;

import com.lucas.crypto_portfolio.entity.Asset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AssetRepository  extends JpaRepository<Asset, Long> {
    Optional<Asset> findBySymbol(String symbol);
}
