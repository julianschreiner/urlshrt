package com.urlshortener.domain.urlshortener.repository;

import com.urlshortener.domain.urlshortener.entity.AssignedHashEntity;

public interface AssignedHashesRepositoryCustom {

    /**
     * Atomically claims one hash from the available pool and assigns it to
     * {@code destinationUrl}. Throws if no hash is available.
     */
    AssignedHashEntity claimAndAssign(String destinationUrl);
}
