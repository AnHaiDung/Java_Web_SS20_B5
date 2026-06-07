package com.demo.ss20_b5.service;

import com.demo.ss20_b5.dto.TicketAvailableResponse;
import com.demo.ss20_b5.entity.TicketCategory;
import com.demo.ss20_b5.repository.TicketCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketCategoryRepository ticketCategoryRepository;

    public Map<String, List<TicketAvailableResponse>> getAvailableTickets() {
        return ticketCategoryRepository.findAll()
                .stream()
                .filter(ticket -> ticket.getRemainingQuantity() > 0)
                .collect(Collectors.groupingBy(
                        ticket -> ticket.getConcert().getName(),
                        Collectors.mapping(this::toResponse, Collectors.toList())
                ));
    }

    private TicketAvailableResponse toResponse(TicketCategory ticket) {
        return new TicketAvailableResponse(
                ticket.getId(),
                ticket.getName(),
                ticket.getPrice(),
                ticket.getRemainingQuantity()
        );
    }
}
