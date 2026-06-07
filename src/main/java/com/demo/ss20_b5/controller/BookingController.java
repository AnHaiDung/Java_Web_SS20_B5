package com.demo.ss20_b5.controller;

import com.demo.ss20_b5.dto.BookingResponse;
import com.demo.ss20_b5.dto.CheckoutRequest;
import com.demo.ss20_b5.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/concert/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @PostMapping("/checkout")
    public ResponseEntity<BookingResponse> checkout(@Valid @RequestBody CheckoutRequest request) {
        return ResponseEntity.ok(bookingService.checkout(request));
    }
}
