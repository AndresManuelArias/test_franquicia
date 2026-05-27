package com.company.franchise.infrastructure.persistence.mongodb;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "franchises")
public class FranchiseDocument {

    @Id
    private String id;
    private String name;
    private LocalDateTime createdAt;
    private List<BranchDocument> branches;

    public FranchiseDocument() {
    }

    public FranchiseDocument(String id, String name, LocalDateTime createdAt, List<BranchDocument> branches) {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
        this.branches = branches;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<BranchDocument> getBranches() {
        return branches;
    }

    public void setBranches(List<BranchDocument> branches) {
        this.branches = branches;
    }
}
