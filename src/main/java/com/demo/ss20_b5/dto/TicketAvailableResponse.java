package com.demo.ss20_b5.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TicketAvailableResponse {
    private Long ticketCategoryId;
    private String ticketName;
    private Double price;
    private Integer remainingQuantity;
}
