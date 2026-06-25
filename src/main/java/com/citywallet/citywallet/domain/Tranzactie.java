package com.citywallet.citywallet.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tranzactie")
@Getter
@Setter
public class Tranzactie {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Card card;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "type")
    private String type;

    @Column(name = "category")
    private String category;

    @Column(name = "status")
    private String status;

    @Column(name = "description")
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToOne(mappedBy = "tranzactie", fetch = FetchType.LAZY)
    private Abonament abonament;

    @OneToOne(mappedBy = "tranzactie", fetch = FetchType.LAZY)
    private Bilet bilet;

    @OneToOne(mappedBy = "tranzactie", fetch = FetchType.LAZY)
    private ChitantaSgr chitantaSgr;
}
