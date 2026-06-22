package com.citywallet.citywallet.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "bilet")
@Getter
@Setter
public class Bilet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser appUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "eveniment_id", nullable = false)
    private Eveniment eveniment;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tranzactie_id")
    private Tranzactie tranzactie;

    @Column(name = "linie")
    private String linie;

    @Column(name = "tip")
    private String tip;

    @Column(name = "qr_code")
    private String qrCode;

    @Column(name = "status")
    private String status;

    @Column(name = "purchased_at")
    private LocalDateTime purchasedAt;
}
