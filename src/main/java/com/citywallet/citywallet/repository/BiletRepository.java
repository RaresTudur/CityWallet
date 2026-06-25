package com.citywallet.citywallet.repository;

import com.citywallet.citywallet.domain.Bilet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BiletRepository extends JpaRepository<Bilet, UUID> {
    List<Bilet> findByAppUserIdOrderByPurchasedAtDesc(UUID appUserId);
    Page<Bilet> findByAppUserId(UUID appUserId, Pageable pageable);
}
