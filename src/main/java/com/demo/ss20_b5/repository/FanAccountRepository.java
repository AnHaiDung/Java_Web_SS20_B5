package com.demo.ss20_b5.repository;

import com.demo.ss20_b5.entity.FanAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FanAccountRepository extends JpaRepository<FanAccount, Long> {
    Optional<FanAccount> findByEmail(String email);

    boolean existsByEmail(String email);
}
