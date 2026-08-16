package com.urlshortener.domain.urlshortener.repository;

import com.urlshortener.domain.urlshortener.entity.AvailableHashEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AvailableHashesRepository extends JpaRepository<AvailableHashEntity, String> {

    @Query(value = "SELECT hash FROM available_hashes TABLESAMPLE SYSTEM (0.01) LIMIT 1 FOR UPDATE SKIP LOCKED",
            nativeQuery = true)
    Optional<String> lockNextHash();
}
