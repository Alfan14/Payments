package com.bayar.payments.service.service;

import com.bayar.payments.service.dto.GatewayResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MockPaymentGateway implements PaymentGateway {
    @Override
    public GatewayResponse process(String cardNumber, double amount) {
        log.info("Processing payment - Amount: ${}, Card: ****{}",
                amount, cardNumber.substring(Math.max(0, cardNumber.length() - 4)));

        try {
            Thread.sleep(100);

            if (amount <= 0 || cardNumber.startsWith("0000")) {
                log.warn("Payment failed - Invalid card or amount");
                return new GatewayResponse(false);
            }

            log.info("Payment processed successfully");
            return new GatewayResponse(true);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Payment processing interrupted", e);
            return new GatewayResponse(false);
        }
    }
}
