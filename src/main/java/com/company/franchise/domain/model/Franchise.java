package com.company.franchise.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Franchise {

    private final String id;
    private String name;
    private final LocalDateTime createdAt;

    private Franchise(String id, String name, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
    }

    public static Franchise create(String name) {
        return new Franchise(UUID.randomUUID().toString(), name, LocalDateTime.now());
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void updateName(String name) {
        this.name = name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String id;
        private String name;
        private LocalDateTime createdAt;

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Franchise build() {
            return new Franchise(id, name, createdAt);
        }
    }
}
