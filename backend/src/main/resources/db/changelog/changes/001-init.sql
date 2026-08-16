--liquibase formatted sql

--changeset urlshortener:001-init
CREATE TABLE available_hashes (
    hash varchar(6) primary key
);

CREATE TABLE assigned_hashes (
    id uuid primary key,
    hash varchar(6) unique,
    destination_url varchar(2048),
    created_at timestamp
);

CREATE INDEX idx_assigned_hashes_created_at ON assigned_hashes (created_at);
