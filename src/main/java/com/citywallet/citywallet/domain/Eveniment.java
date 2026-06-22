package com.citywallet.citywallet.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "eveniment")
@Getter
@Setter
public class Eveniment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "location")
    private String location;

    @Column(name = "event_date")
    private LocalDateTime eventDate;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Column(name = "total_seats")
    private Integer totalSeats;

    @Column(name = "available_seats")
    private Integer availableSeats;

    @OneToMany(mappedBy = "eveniment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Bilet> bilete = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = "eveniment_tag_eveniment",
        joinColumns = @JoinColumn(name = "eveniment_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_eveniment_id")
    )
    private List<TagEveniment> tagEvenimente = new ArrayList<>();
}
