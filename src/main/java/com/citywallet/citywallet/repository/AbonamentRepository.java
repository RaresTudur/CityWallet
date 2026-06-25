package com.citywallet.citywallet.repository;

import com.citywallet.citywallet.domain.Abonament;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AbonamentRepository extends JpaRepository<Abonament, UUID> {
    List<Abonament> findByAppUserId(UUID appUserId);
    List<Abonament> findByAppUserIdAndStatusNotOrderByValidFromDesc(UUID appUserId, String status);
    Page<Abonament> findByAppUserIdAndStatusNot(UUID appUserId, String status, Pageable pageable);
    boolean existsByAppUserIdAndTipAndValidUntilGreaterThanEqual(UUID appUserId, String tip, java.time.LocalDate date);
    List<Abonament> findByStatusAndValidUntilBefore(String status, java.time.LocalDate date);
    List<Abonament> findByAppUserIdAndTipAndStatus(UUID appUserId, String tip, String status);
}
