package com.company.franchise.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Franchise {

    private final String id;
    private String name;
    private final LocalDateTime createdAt;
    private final List<Branch> branches;

    private Franchise(String id, String name, LocalDateTime createdAt, List<Branch> branches) {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
        this.branches = new ArrayList<>(branches != null ? branches : List.of());
    }

    public static Franchise create(String name) {
        return new Franchise(UUID.randomUUID().toString(), name, LocalDateTime.now(), new ArrayList<>());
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

    public List<Branch> getBranches() {
        return List.copyOf(branches);
    }

    public void addBranch(Branch branch) {
        branches.add(branch);
    }

    public Branch findBranchById(String id) {
        return branches.stream()
                .filter(b -> b.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String id;
        private String name;
        private LocalDateTime createdAt;
        private List<Branch> branches;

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

        public Builder branches(List<Branch> branches) {
            this.branches = branches;
            return this;
        }

        public Franchise build() {
            return new Franchise(id, name, createdAt, branches);
        }
    }
}
