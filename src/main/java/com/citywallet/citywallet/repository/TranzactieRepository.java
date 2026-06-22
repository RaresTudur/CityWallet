package com.citywallet.citywallet.repository;

import com.citywallet.citywallet.domain.Tranzactie;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface TranzactieRepository extends JpaRepository<Tranzactie, UUID> {
    List<Tranzactie> findByWalletIdOrderByCreatedAtDesc(UUID walletId);
}
