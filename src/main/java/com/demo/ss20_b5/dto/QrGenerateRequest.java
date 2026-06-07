package com.demo.ss20_b5.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class QrGenerateRequest {
    private Long orderId;
    private String fanEmail;
}
