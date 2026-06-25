package com.citywallet.citywallet.repository;

import com.citywallet.citywallet.domain.Tranzactie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface TranzactieRepository extends JpaRepository<Tranzactie, UUID> {
    List<Tranzactie> findByCardIdOrderByCreatedAtDesc(UUID cardId);

    @Query("SELECT t FROM Tranzactie t WHERE t.card.wallet.appUser.id = :userId ORDER BY t.createdAt DESC")
    List<Tranzactie> findByUserId(@Param("userId") UUID userId);

    @Query("SELECT t FROM Tranzactie t WHERE t.card.wallet.appUser.id = :userId")
    Page<Tranzactie> findByUserIdPage(@Param("userId") UUID userId, Pageable pageable);
}
