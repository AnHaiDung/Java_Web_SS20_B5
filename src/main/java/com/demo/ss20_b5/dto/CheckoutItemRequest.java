package com.demo.ss20_b5.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckoutItemRequest {
    @NotNull
    private Long ticketCategoryId;

    @NotNull
    @Min(1)
    private Integer quantity;
}
