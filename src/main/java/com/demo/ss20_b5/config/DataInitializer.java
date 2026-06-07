package com.demo.ss20_b5.config;

import com.demo.ss20_b5.entity.Concert;
import com.demo.ss20_b5.entity.FanAccount;
import com.demo.ss20_b5.entity.TicketCategory;
import com.demo.ss20_b5.repository.ConcertRepository;
import com.demo.ss20_b5.repository.FanAccountRepository;
import com.demo.ss20_b5.repository.TicketCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {
    private final FanAccountRepository fanAccountRepository;
    private final ConcertRepository concertRepository;
    private final TicketCategoryRepository ticketCategoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Bean
    public CommandLineRunner seedData() {
        return args -> {
            dropOldBooleanColumn("revoked");
            dropOldBooleanColumn("expired");

            if (!fanAccountRepository.existsByEmail("fan@example.com")) {
                fanAccountRepository.save(FanAccount.builder()
                        .email("fan@example.com")
                        .password(passwordEncoder.encode("123456"))
                        .fullName("Newbie Fan")
                        .role("ROLE_FAN")
                        .build());
            }

            if (!concertRepository.existsByName("Indie Night 2026")) {
                Concert concert = concertRepository.save(Concert.builder()
                        .name("Indie Night 2026")
                        .showDate(LocalDateTime.of(2026, 8, 20, 19, 30))
                        .location("Ha Noi")
                        .build());

                ticketCategoryRepository.saveAll(List.of(
                        TicketCategory.builder().concert(concert).name("VVIP").price(2500000D).remainingQuantity(20).build(),
                        TicketCategory.builder().concert(concert).name("VIP").price(1500000D).remainingQuantity(50).build(),
                        TicketCategory.builder().concert(concert).name("GA").price(700000D).remainingQuantity(100).build()
                ));
            }
        };
    }

    private void dropOldBooleanColumn(String columnName) {
        try {
            jdbcTemplate.execute("ALTER TABLE auth_session DROP COLUMN " + columnName);
        } catch (Exception exception) {
            // Column da duoc xoa hoac bang chua ton tai trong lan chay dau tien.
        }
    }
}
