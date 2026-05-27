package com.company.franchise.interfaces.response;

import java.util.List;

public record BranchResponse(String id, String name, List<ProductResponse> products) {
}

