package com.citywallet.citywallet.repository;

import com.citywallet.citywallet.domain.TagEveniment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface TagEvenimentRepository extends JpaRepository<TagEveniment, UUID> {
}
