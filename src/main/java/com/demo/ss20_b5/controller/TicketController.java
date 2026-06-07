package com.demo.ss20_b5.controller;

import com.demo.ss20_b5.dto.TicketAvailableResponse;
import com.demo.ss20_b5.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/concert/tickets")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService ticketService;

    @GetMapping("/available")
    public ResponseEntity<Map<String, List<TicketAvailableResponse>>> getAvailableTickets() {
        return ResponseEntity.ok(ticketService.getAvailableTickets());
    }
}
