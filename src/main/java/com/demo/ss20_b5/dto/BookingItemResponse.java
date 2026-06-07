package com.demo.ss20_b5.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookingItemResponse {
    private Long ticketCategoryId;
    private String ticketName;
    private Integer quantity;
    private Double subTotal;
}
