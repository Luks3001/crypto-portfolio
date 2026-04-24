package com.lucas.crypto_portfolio.repository;

import com.lucas.crypto_portfolio.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserId(Long userId);
    List<Transaction> findByUserIdAndAssetId(Long userId,Long assetId);
    java.util.Optional<Transaction> findByIdAndUserId(Long id, Long userId);
    boolean existsByAssetId(Long assetId);
    void deleteByUserId(Long userId);
}

