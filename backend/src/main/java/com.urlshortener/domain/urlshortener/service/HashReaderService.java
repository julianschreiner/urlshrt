package com.urlshortener.domain.urlshortener.service;

import com.urlshortener.domain.urlshortener.entity.AssignedHashEntity;
import com.urlshortener.domain.urlshortener.repository.AssignedHashesRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.NoSuchElementException;

@Service
public class HashReaderService {
    private final HashCacheService hashCacheService;
    private final AssignedHashesRepository assignedHashesRepository;

    HashReaderService(HashCacheService hashCacheService, AssignedHashesRepository assignedHashesRepository) {
        this.hashCacheService = hashCacheService;
        this.assignedHashesRepository = assignedHashesRepository;
    }

    public String receiveUrl(String hash) throws NoSuchElementException {
        String destinationUrl = this.hashCacheService.findHash(hash);
        if (destinationUrl != null) {
            return destinationUrl;
        }

        AssignedHashEntity assigned = this.assignedHashesRepository.findByHash(hash)
                .orElseThrow(() ->  new NoSuchElementException("Hash not found: " + hash));

        this.hashCacheService.create(assigned.getHash(), assigned.getDestinationUrl(), Duration.ofHours(3));
        return assigned.getDestinationUrl();
    }

}
