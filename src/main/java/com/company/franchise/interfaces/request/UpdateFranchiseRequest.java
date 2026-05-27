package com.company.franchise.interfaces.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateFranchiseRequest(
        @NotBlank(message = "Franchise name is required") String name) {
}
