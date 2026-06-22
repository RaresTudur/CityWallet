package com.citywallet.citywallet.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "chitanta_sgr")
@Getter
@Setter
public class ChitantaSgr {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser appUser;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tranzactie_id")
    private Tranzactie tranzactie;

    @Column(name = "sgr_code")
    private String sgrCode;

    @Column(name = "valoare", nullable = false)
    private BigDecimal valoare;

    @Column(name = "status")
    private String status;

    @Column(name = "issuer_location")
    private String issuerLocation;

    @Column(name = "redeemed_at")
    private LocalDateTime redeemedAt;
}
