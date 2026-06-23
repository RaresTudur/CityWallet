package com.citywallet.citywallet.repository;

import com.citywallet.citywallet.domain.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CardRepository extends JpaRepository<Card, UUID> {
    List<Card> findByWalletId(UUID walletId);
    Optional<Card> findByWalletIdAndType(UUID walletId, String type);
}
