package com.urlshortener.domain.urlshortener.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "assigned_hashes")
public class AssignedHashEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "hash", length = 6, unique = true)
    private String hash;

    @Column(name = "destination_url", length = 2048)
    private String destinationUrl;

    @Column(name = "created_at")
    private Instant createdAt;

    protected AssignedHashEntity() {
    }

    public AssignedHashEntity(UUID id, String hash, String destinationUrl, Instant createdAt) {
        this.id = id;
        this.hash = hash;
        this.destinationUrl = destinationUrl;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public String getDestinationUrl() {
        return destinationUrl;
    }

    public void setDestinationUrl(String destinationUrl) {
        this.destinationUrl = destinationUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
