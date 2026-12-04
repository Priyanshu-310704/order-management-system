package com.prysh.order_service.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record OrderRequest(
        @NotNull(message = "User id is required")
        @Positive(message = "user id must be positive")
        Long userId,

        @NotEmpty(message = "Order must contain atleast one item")
        List<@Valid OrderItemRequest> items

) {
}
