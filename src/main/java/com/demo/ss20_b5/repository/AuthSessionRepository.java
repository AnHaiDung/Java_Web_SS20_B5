package com.demo.ss20_b5.repository;

import com.demo.ss20_b5.entity.AuthSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AuthSessionRepository extends JpaRepository<AuthSession, Long> {
    Optional<AuthSession> findByRefreshTokenValue(String refreshTokenValue);

    List<AuthSession> findAllByFanIdAndRevokedFalseAndExpiredFalse(Long fanId);
}
