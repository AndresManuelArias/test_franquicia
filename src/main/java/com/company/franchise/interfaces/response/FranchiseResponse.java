package com.company.franchise.interfaces.response;

import java.time.LocalDateTime;
import java.util.List;

public record FranchiseResponse(String id, String name, LocalDateTime createdAt, List<BranchResponse> branches) {
}
