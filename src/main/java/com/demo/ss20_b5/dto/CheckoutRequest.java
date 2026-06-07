package com.demo.ss20_b5.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CheckoutRequest {
    @Valid
    @NotEmpty
    private List<CheckoutItemRequest> items;
}
