package com.demo.ss20_b5.client;

import com.demo.ss20_b5.dto.QrGenerateRequest;
import com.demo.ss20_b5.dto.QrGenerateResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "qr-generator-client", url = "${qr.service.url}")
public interface QrGeneratorClient {
    @PostMapping("/mock-qr/generate")
    QrGenerateResponse generateQr(@RequestBody QrGenerateRequest request);
}
