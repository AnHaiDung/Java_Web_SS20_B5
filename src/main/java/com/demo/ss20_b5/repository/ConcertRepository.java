package com.demo.ss20_b5.repository;

import com.demo.ss20_b5.entity.Concert;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConcertRepository extends JpaRepository<Concert, Long> {
    boolean existsByName(String name);
}
