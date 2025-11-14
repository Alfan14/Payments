package com.bayar.payments.service.service;

import com.bayar.payments.service.dto.GatewayResponse;

public interface PaymentGateway {
        GatewayResponse process(String cardNumber, double amount);
}

