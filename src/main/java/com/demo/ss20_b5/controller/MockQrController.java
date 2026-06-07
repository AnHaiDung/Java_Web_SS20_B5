package com.demo.ss20_b5.controller;

import com.demo.ss20_b5.dto.QrGenerateRequest;
import com.demo.ss20_b5.dto.QrGenerateResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mock-qr")
public class MockQrController {
    @PostMapping("/generate")
    public QrGenerateResponse generate(@RequestBody QrGenerateRequest request) {
        QrGenerateResponse response = new QrGenerateResponse();
        response.setQrCodeUrl("https://mock.com/qr/" + request.getOrderId() + ".png");
        return response;
    }
}
