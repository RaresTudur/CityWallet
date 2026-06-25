package com.citywallet.citywallet.repository;

import com.citywallet.citywallet.domain.Eveniment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface EvenimentRepository extends JpaRepository<Eveniment, UUID> {
    Page<Eveniment> findByTagEvenimenteId(UUID tagId, Pageable pageable);
}
