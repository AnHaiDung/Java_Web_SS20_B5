package com.demo.ss20_b5.dto;

import com.demo.ss20_b5.entity.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class BookingResponse {
    private Long orderId;
    private Double totalAmount;
    private String qrCodeUrl;
    private BookingStatus status;
    private List<BookingItemResponse> items;
}
