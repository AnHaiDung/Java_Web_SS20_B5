package com.demo.ss20_b5.repository;

import com.demo.ss20_b5.entity.TicketCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketCategoryRepository extends JpaRepository<TicketCategory, Long> {
    List<TicketCategory> findAllByIdIn(List<Long> ids);
}
