package com.urlshortener.domain.urlshortener.repository;

import com.github.f4b6a3.uuid.UuidCreator;
import com.urlshortener.domain.urlshortener.entity.AssignedHashEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.Instant;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class AssignedHashesRepositoryImpl implements AssignedHashesRepositoryCustom {

    private static final int MAX_LOCK_ATTEMPTS = 5;

    private final AvailableHashesRepository availableHashesRepository;

    @PersistenceContext
    private EntityManager entityManager;

    AssignedHashesRepositoryImpl(AvailableHashesRepository availableHashesRepository) {
        this.availableHashesRepository = availableHashesRepository;
    }

    @Override
    @Transactional
    public AssignedHashEntity claimAndAssign(String destinationUrl) throws NoSuchElementException {
        String hash = null;
        for (int attempt = 0; attempt < MAX_LOCK_ATTEMPTS && hash == null; attempt++) {
            hash = availableHashesRepository.lockNextHash().orElse(null);
        }
        if (hash == null) {
            throw new NoSuchElementException("No available hashes left to assign");
        }
        availableHashesRepository.deleteById(hash);

        AssignedHashEntity assignedHashEntity =
                new AssignedHashEntity(UuidCreator.getTimeOrderedEpoch(), hash, destinationUrl, Instant.now());
        entityManager.persist(assignedHashEntity);
        return assignedHashEntity;
    }
}
