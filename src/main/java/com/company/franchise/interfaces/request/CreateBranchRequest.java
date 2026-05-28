package com.company.franchise.interfaces.request;

import jakarta.validation.constraints.NotBlank;

public record CreateBranchRequest(
        @NotBlank(message = "Branch name is required") String name) {
}
