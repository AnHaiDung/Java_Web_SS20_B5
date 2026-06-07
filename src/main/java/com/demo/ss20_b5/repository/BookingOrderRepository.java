package com.demo.ss20_b5.repository;

import com.demo.ss20_b5.entity.BookingOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingOrderRepository extends JpaRepository<BookingOrder, Long> {
}
