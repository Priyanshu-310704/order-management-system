package com.prysh.order_service.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record OrderItemRequest(
        @NotNull(message = "productId is required")
        @Positive(message = "productId must be greater than zero")
        Long productId,
        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than zero")
        Integer quantity
//        @NotNull(message = "Unit price is required")
//        @DecimalMin(value = "0.01",message = "unip price must be greater than 0")
//        @Digits(
//                integer = 10,
//                fraction = 2,
//                message = "unit price must have upto 10 integers and 2 decimal places"
//        )
//        BigDecimal unitPrice
) {
}
