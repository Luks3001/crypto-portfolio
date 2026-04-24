package com.lucas.crypto_portfolio.service;

import com.lucas.crypto_portfolio.dto.request.UpdateTransactionRequest;
import com.lucas.crypto_portfolio.entity.Asset;
import com.lucas.crypto_portfolio.entity.Transaction;
import com.lucas.crypto_portfolio.entity.User;
import com.lucas.crypto_portfolio.enums.TransactionType;
import com.lucas.crypto_portfolio.exception.AssetNotFoundException;
import com.lucas.crypto_portfolio.exception.InvalidTransactionStateException;
import com.lucas.crypto_portfolio.exception.TransactionNotFoundException;
import com.lucas.crypto_portfolio.exception.UserNotFoundException;
import com.lucas.crypto_portfolio.repository.AssetRepository;
import com.lucas.crypto_portfolio.repository.TransactionRepository;
import com.lucas.crypto_portfolio.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final AssetRepository assetRepository;

    @Transactional
    public Transaction createTransaction(String userEmail, Long assetId, Transaction transaction) {
        User user = findUserByEmail(userEmail);
        Asset asset = findAssetById(assetId);

        transaction.setUser(user);
        transaction.setAsset(asset);
        transaction.setCreatedAt(LocalDateTime.now());
        validateAssetBalance(user.getId(), assetId, null, getTransactionEffect(transaction), asset.getSymbol());

        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction updateTransaction(String userEmail, Long transactionId, UpdateTransactionRequest request) {
        User user = findUserByEmail(userEmail);
        Transaction existingTransaction = transactionRepository.findByIdAndUserId(transactionId, user.getId())
                .orElseThrow(() -> new TransactionNotFoundException(transactionId));

        Asset updatedAsset = request.assetId() != null
                ? findAssetById(request.assetId())
                : existingTransaction.getAsset();
        TransactionType updatedType = request.type() != null
                ? TransactionType.valueOf(request.type().toUpperCase())
                : existingTransaction.getType();
        Double updatedQuantity = request.quantity() != null ? request.quantity() : existingTransaction.getQuantity();
        Double updatedPrice = request.price() != null ? request.price() : existingTransaction.getPrice();

        if (updatedAsset.getId().equals(existingTransaction.getAsset().getId())) {
            validateAssetBalance(
                    user.getId(),
                    updatedAsset.getId(),
                    existingTransaction.getId(),
                    getTransactionEffect(updatedType, updatedQuantity),
                    updatedAsset.getSymbol()
            );
        } else {
            validateAssetBalance(
                    user.getId(),
                    existingTransaction.getAsset().getId(),
                    existingTransaction.getId(),
                    0.0,
                    existingTransaction.getAsset().getSymbol()
            );
            validateAssetBalance(
                    user.getId(),
                    updatedAsset.getId(),
                    existingTransaction.getId(),
                    getTransactionEffect(updatedType, updatedQuantity),
                    updatedAsset.getSymbol()
            );
        }

        existingTransaction.setAsset(updatedAsset);
        existingTransaction.setType(updatedType);
        existingTransaction.setQuantity(updatedQuantity);
        existingTransaction.setPrice(updatedPrice);

        return transactionRepository.save(existingTransaction);
    }

    @Transactional
    public void deleteTransaction(String userEmail, Long transactionId) {
        User user = findUserByEmail(userEmail);
        Transaction transaction = transactionRepository.findByIdAndUserId(transactionId, user.getId())
                .orElseThrow(() -> new TransactionNotFoundException(transactionId));

        validateAssetBalance(
                user.getId(),
                transaction.getAsset().getId(),
                transaction.getId(),
                0.0,
                transaction.getAsset().getSymbol()
        );

        transactionRepository.delete(transaction);
    }

    private User findUserByEmail(String userEmail) {
        return userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException(userEmail));
    }

    private Asset findAssetById(Long assetId) {
        return assetRepository.findById(assetId)
                .orElseThrow(() -> new AssetNotFoundException(assetId));
    }

    private void validateAssetBalance(
            Long userId,
            Long assetId,
            Long excludedTransactionId,
            double candidateEffect,
            String assetSymbol
    ) {
        double currentQuantity = calculateUserAssetQuantity(userId, assetId, excludedTransactionId);
        double resultingQuantity = currentQuantity + candidateEffect;

        if (resultingQuantity < 0) {
            throw new InvalidTransactionStateException(assetSymbol);
        }
    }

    private double getTransactionEffect(Transaction transaction) {
        return getTransactionEffect(transaction.getType(), transaction.getQuantity());
    }

    private double getTransactionEffect(TransactionType type, Double quantity) {
        return type == TransactionType.BUY ? quantity : -quantity;
    }

    private double calculateUserAssetQuantity(Long userId, Long assetId, Long excludedTransactionId) {
        var transactions = transactionRepository.findByUserIdAndAssetId(userId, assetId);
        double quantity = 0.0;
        for (var t : transactions) {
            if (excludedTransactionId != null && excludedTransactionId.equals(t.getId())) {
                continue;
            }
            quantity += getTransactionEffect(t);
        }
        return quantity;
    }
}
