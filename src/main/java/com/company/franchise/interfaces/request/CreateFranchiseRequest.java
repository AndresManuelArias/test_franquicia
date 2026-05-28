package com.company.franchise.interfaces.request;

import jakarta.validation.constraints.NotBlank;

public record CreateFranchiseRequest(
        @NotBlank(message = "Franchise name is required") String name) {
}
