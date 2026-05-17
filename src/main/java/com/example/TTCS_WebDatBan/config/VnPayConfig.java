package com.example.TTCS_WebDatBan.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class VnPayConfig {

    @Value("${vnpay.tmn-code}")
    public String tmnCode;

    @Value("${vnpay.hash-secret}")
    public String hashSecret;

    @Value("${vnpay.pay-url}")
    public String payUrl;

    @Value("${vnpay.return-url}")
    public String returnUrl;
}