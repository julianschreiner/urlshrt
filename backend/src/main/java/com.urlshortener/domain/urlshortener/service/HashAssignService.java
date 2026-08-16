package com.urlshortener.domain.urlshortener.service;

import com.urlshortener.domain.urlshortener.entity.AssignedHashEntity;
import com.urlshortener.domain.urlshortener.repository.AssignedHashesRepositoryCustom;
import com.urlshortener.domain.urlshortener.repository.AssignedHashesRepositoryImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.NoSuchElementException;

@Service
public class HashAssignService {
    private final static Logger LOG = LoggerFactory.getLogger(HashAssignService.class);
    private final HashCacheService hashCashService;
    private final AssignedHashesRepositoryCustom assignedHashesRepository;

    HashAssignService(HashCacheService hashCashService, AssignedHashesRepositoryCustom  assignedHashesRepository) {
        this.hashCashService =  hashCashService;
        this.assignedHashesRepository = assignedHashesRepository;
    }

    public String assign(String destinationUrl) {
        AssignedHashEntity assigned = null;
        try {
            assigned = this.assignedHashesRepository.claimAndAssign(destinationUrl);
        } catch (NoSuchElementException $e) {
            LOG.error("No free hash available", $e);
            return null;
        }

        this.hashCashService.create(assigned.getHash(), assigned.getDestinationUrl(), Duration.ofHours(3));

        return assigned.getHash();
    }



}
