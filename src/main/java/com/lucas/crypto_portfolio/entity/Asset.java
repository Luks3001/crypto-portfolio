package com.lucas.crypto_portfolio.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "assets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Asset {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (nullable = false, unique = true)
    private String symbol;

    @Column (nullable = false)
    private String name;

    @Column(name = "coin_gecko_id")
    private String coinGeckoId;
}
