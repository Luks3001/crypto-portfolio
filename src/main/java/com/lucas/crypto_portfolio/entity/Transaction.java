package com.lucas.crypto_portfolio.entity;

import com.lucas.crypto_portfolio.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.resource.transaction.spi.TransactionStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn (name = "user_id",nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn (name = "asset_id", nullable = false)
    private Asset asset;

    @Enumerated(EnumType.STRING)
    private TransactionType type;

    @Column(nullable = false)
    private Double quantity;

    @Column(nullable = false)
    private Double price;

    private LocalDateTime createdAt;
}
