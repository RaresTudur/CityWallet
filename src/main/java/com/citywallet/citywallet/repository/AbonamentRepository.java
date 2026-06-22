package com.citywallet.citywallet.repository;

import com.citywallet.citywallet.domain.Abonament;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface AbonamentRepository extends JpaRepository<Abonament, UUID> {
    List<Abonament> findByAppUserIdOrderByValidFromDesc(UUID appUserId);
}
