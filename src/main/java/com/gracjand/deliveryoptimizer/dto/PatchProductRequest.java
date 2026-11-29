package com.gracjand.deliveryoptimizer.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PatchProductRequest(

        @Pattern(regexp = ".*\\S.*", message = "must not be blank")
        @Size(max = 100)
        String name,

        @Positive
        @Digits(integer = 8, fraction = 2)
        BigDecimal price) {
}