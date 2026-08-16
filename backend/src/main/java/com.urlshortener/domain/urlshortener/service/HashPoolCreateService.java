package com.urlshortener.domain.urlshortener.service;

import com.urlshortener.domain.urlshortener.entity.AvailableHashEntity;
import com.urlshortener.domain.urlshortener.repository.AvailableHashesRepository;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class HashPoolCreateService {

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int HASH_LENGTH = 6;
    private static final long TARGET_POOL_SIZE = 10_000_000;
    private static final int BATCH_SIZE = 5_000;

    private final AvailableHashesRepository availableHashesRepository;
    private final TransactionTemplate transactionTemplate;
    private final SecureRandom random = new SecureRandom();

    HashPoolCreateService(AvailableHashesRepository availableHashesRepository,
            PlatformTransactionManager transactionManager) {
        this.availableHashesRepository = availableHashesRepository;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public void createAvailableHashes() {
        createAvailableHashes(TARGET_POOL_SIZE);
    }

    void createAvailableHashes(long targetCount) {
        long inserted = 0;
        while (inserted < targetCount) {
            int batchSize = (int) Math.min(BATCH_SIZE, targetCount - inserted);
            inserted += insertBatch(batchSize);
        }
    }

    private int insertBatch(int batchSize) {
        List<AvailableHashEntity> batch = generateBatch(batchSize);
        try {
            transactionTemplate.executeWithoutResult(
                    status -> availableHashesRepository.saveAll(batch)
            );
            return batchSize;
        } catch (DataIntegrityViolationException hashAlreadyTaken) {
            return 0;
        }
    }

    private List<AvailableHashEntity> generateBatch(int batchSize) {
        Set<String> hashes = new HashSet<>(batchSize * 2);
        while (hashes.size() < batchSize) {
            hashes.add(generateHash());
        }

        List<AvailableHashEntity> batch = new ArrayList<>(hashes.size());
        for (String hash : hashes) {
            batch.add(new AvailableHashEntity(hash));
        }
        return batch;
    }

    private String generateHash() {
        StringBuilder hash = new StringBuilder(HASH_LENGTH);
        for (int i = 0; i < HASH_LENGTH; i++) {
            hash.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return hash.toString();
    }
}
