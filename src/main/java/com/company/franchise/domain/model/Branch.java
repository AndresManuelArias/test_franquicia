package com.company.franchise.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Branch {

    private final String id;
    private String name;
    private final List<Product> products;

    public Branch(String id, String name, List<Product> products) {
        this.id = id;
        this.name = name;
        this.products = new ArrayList<>(products != null ? products : List.of());
    }

    public static Branch create(String name) {
        return new Branch(UUID.randomUUID().toString(), name, new ArrayList<>());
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

    public List<Product> getProducts() {
        return List.copyOf(products);
    }

    public void addProduct(Product product) {
        products.add(product);
    }

    public void removeProduct(String productId) {
        products.removeIf(p -> p.getId().equals(productId));
    }

    public Product findProductById(String id) {
        return products.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String id;
        private String name;
        private List<Product> products;

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder products(List<Product> products) {
            this.products = products;
            return this;
        }

        public Branch build() {
            return new Branch(id, name, products);
        }
    }
}
