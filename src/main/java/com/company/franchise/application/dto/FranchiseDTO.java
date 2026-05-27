package com.company.franchise.application.dto;

import java.time.LocalDateTime;

public record FranchiseDTO(String id, String name, LocalDateTime createdAt) {
}
