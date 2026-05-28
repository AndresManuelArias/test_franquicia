package com.company.franchise.application.dto;

import java.util.List;

public record BranchDTO(String id, String name, List<ProductDTO> products) {
}

