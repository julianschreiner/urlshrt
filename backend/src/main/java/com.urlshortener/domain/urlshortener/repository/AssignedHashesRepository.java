package com.urlshortener.domain.urlshortener.repository;

import com.urlshortener.domain.urlshortener.entity.AssignedHashEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignedHashesRepository
        extends JpaRepository<AssignedHashEntity, UUID>, AssignedHashesRepositoryCustom {

    Optional<AssignedHashEntity> findByHash(String hash);
}
