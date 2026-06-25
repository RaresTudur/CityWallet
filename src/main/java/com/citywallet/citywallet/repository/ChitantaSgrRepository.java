package com.citywallet.citywallet.repository;

import com.citywallet.citywallet.domain.ChitantaSgr;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChitantaSgrRepository extends JpaRepository<ChitantaSgr, UUID> {
    List<ChitantaSgr> findByAppUserIdOrderByRedeemedAtDesc(UUID appUserId);
    Page<ChitantaSgr> findByAppUserId(UUID appUserId, Pageable pageable);
    Optional<ChitantaSgr> findBySgrCode(String sgrCode);
}
