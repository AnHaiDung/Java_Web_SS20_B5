package com.demo.ss20_b5.service;

import com.demo.ss20_b5.client.QrGeneratorClient;
import com.demo.ss20_b5.dto.*;
import com.demo.ss20_b5.entity.*;
import com.demo.ss20_b5.exception.AppException;
import com.demo.ss20_b5.repository.BookingOrderRepository;
import com.demo.ss20_b5.repository.TicketCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final TicketCategoryRepository ticketCategoryRepository;
    private final BookingOrderRepository bookingOrderRepository;
    private final QrGeneratorClient qrGeneratorClient;

    @Transactional
    public BookingResponse checkout(CheckoutRequest request) {
        FanAccount fan = getCurrentFan();
        Map<Long, Integer> quantityByTicketId = request.getItems()
                .stream()
                .collect(Collectors.toMap(
                        CheckoutItemRequest::getTicketCategoryId,
                        CheckoutItemRequest::getQuantity,
                        Integer::sum
                ));

        List<TicketCategory> tickets = ticketCategoryRepository.findAllByIdIn(new ArrayList<>(quantityByTicketId.keySet()));
        if (tickets.size() != quantityByTicketId.size()) {
            throw new AppException("Co hang ve khong ton tai");
        }

        tickets.stream()
                .filter(ticket -> ticket.getRemainingQuantity() < quantityByTicketId.get(ticket.getId()))
                .findFirst()
                .ifPresent(ticket -> {
                    throw new AppException("Hang ve " + ticket.getName() + " khong du so luong");
                });

        double totalAmount = tickets.stream()
                .mapToDouble(ticket -> ticket.getPrice() * quantityByTicketId.get(ticket.getId()))
                .sum();

        BookingOrder order = bookingOrderRepository.saveAndFlush(BookingOrder.builder()
                .fan(fan)
                .totalAmount(totalAmount)
                .status(BookingStatus.PENDING_QR)
                .items(new ArrayList<>())
                .build());

        Map<Long, TicketCategory> ticketById = tickets.stream()
                .collect(Collectors.toMap(TicketCategory::getId, Function.identity()));

        List<BookingItem> items = quantityByTicketId.entrySet()
                .stream()
                .map(entry -> {
                    TicketCategory ticket = ticketById.get(entry.getKey());
                    return BookingItem.builder()
                            .order(order)
                            .ticketCategory(ticket)
                            .quantity(entry.getValue())
                            .subTotal(ticket.getPrice() * entry.getValue())
                            .build();
                })
                .collect(Collectors.toList());

        tickets.stream()
                .peek(ticket -> ticket.setRemainingQuantity(ticket.getRemainingQuantity() - quantityByTicketId.get(ticket.getId())))
                .collect(Collectors.toList());
        ticketCategoryRepository.saveAll(tickets);

        order.getItems().addAll(items);
        try {
            QrGenerateResponse qrResponse = qrGeneratorClient.generateQr(new QrGenerateRequest(order.getId(), fan.getEmail()));
            order.setQrCodeUrl(qrResponse.getQrCodeUrl());
            order.setStatus(BookingStatus.SUCCESS);
        } catch (Exception exception) {
            order.setQrCodeUrl(null);
            order.setStatus(BookingStatus.PENDING_QR);
        }

        BookingOrder savedOrder = bookingOrderRepository.save(order);
        return toResponse(savedOrder);
    }

    private FanAccount getCurrentFan() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof FanAccount fan) {
            return fan;
        }
        throw new AppException("Chua dang nhap");
    }

    private BookingResponse toResponse(BookingOrder order) {
        return new BookingResponse(
                order.getId(),
                order.getTotalAmount(),
                order.getQrCodeUrl(),
                order.getStatus(),
                order.getItems().stream()
                        .map(item -> new BookingItemResponse(
                                item.getTicketCategory().getId(),
                                item.getTicketCategory().getName(),
                                item.getQuantity(),
                                item.getSubTotal()
                        ))
                        .collect(Collectors.toList())
        );
    }
}
