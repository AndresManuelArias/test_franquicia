package com.company.franchise.application.dto;

import java.time.LocalDateTime;
import java.util.List;

public record FranchiseDTO(String id, String name, LocalDateTime createdAt, List<BranchDTO> branches) {
}
