package com.urlshortener.domain.urlshortener.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "available_hashes")
public class AvailableHashEntity implements Persistable<String> {

    @Id
    @Column(name = "hash", length = 6, nullable = false)
    private String hash;

    @Transient
    private boolean isNew = true;

    protected AvailableHashEntity() {
    }

    public AvailableHashEntity(String hash) {
        this.hash = hash;
    }

    @Override
    public String getId() {
        return hash;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    @PostLoad
    @PostPersist
    void markNotNew() {
        isNew = false;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }
}
