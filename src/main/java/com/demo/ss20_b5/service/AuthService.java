package com.demo.ss20_b5.service;

import com.demo.ss20_b5.dto.AuthResponse;
import com.demo.ss20_b5.dto.LoginRequest;
import com.demo.ss20_b5.dto.RefreshTokenRequest;
import com.demo.ss20_b5.entity.AuthSession;
import com.demo.ss20_b5.entity.FanAccount;
import com.demo.ss20_b5.exception.AppException;
import com.demo.ss20_b5.repository.AuthSessionRepository;
import com.demo.ss20_b5.repository.FanAccountRepository;
import com.demo.ss20_b5.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final FanAccountRepository fanAccountRepository;
    private final AuthSessionRepository authSessionRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        FanAccount fan = fanAccountRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException("Email hoac mat khau khong dung"));

        if (!passwordEncoder.matches(request.getPassword(), fan.getPassword())) {
            throw new AppException("Email hoac mat khau khong dung");
        }

        String refreshToken = jwtService.generateRefreshToken(fan);
        AuthSession session = authSessionRepository.save(AuthSession.builder()
                .fan(fan)
                .refreshTokenValue(refreshToken)
                .revoked(false)
                .expired(false)
                .build());

        return new AuthResponse(jwtService.generateAccessToken(fan, session), refreshToken, "Bearer");
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        AuthSession session = authSessionRepository.findByRefreshTokenValue(request.getRefreshToken())
                .orElseThrow(() -> new AppException("Refresh token khong hop le"));

        if (session.isRevoked() || session.isExpired() || !jwtService.isValid(request.getRefreshToken())) {
            throw new AppException("Refresh token da het han hoac da bi thu hoi");
        }

        return new AuthResponse(
                jwtService.generateAccessToken(session.getFan(), session),
                request.getRefreshToken(),
                "Bearer"
        );
    }

    @Transactional
    public String logout() {
        FanAccount fan = getCurrentFan();
        authSessionRepository.saveAll(
                authSessionRepository.findAllByFanIdAndRevokedFalseAndExpiredFalse(fan.getId())
                        .stream()
                        .peek(session -> session.setRevoked(true))
                        .collect(Collectors.toList())
        );
        SecurityContextHolder.clearContext();
        return "Dang xuat thanh cong";
    }

    private FanAccount getCurrentFan() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof FanAccount fan) {
            return fan;
        }
        throw new AppException("Chua dang nhap");
    }
}
