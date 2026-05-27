package com.company.franchise.interfaces.response;

import java.time.LocalDateTime;

public record FranchiseResponse(String id, String name, LocalDateTime createdAt) {
}
