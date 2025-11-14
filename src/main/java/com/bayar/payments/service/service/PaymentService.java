package com.bayar.payments.service.service;

import com.bayar.payments.service.dto.GatewayResponse;
import com.bayar.payments.service.dto.PaymentRequest;
import com.bayar.payments.service.dto.PaymentResponse;
import com.bayar.payments.service.model.Transaction;
import com.bayar.payments.service.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentGateway paymentGateway;
    private final TransactionRepository transactionRepository;

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        log.info("Starting payment processing for amount: ${}", request.getAmount());

        if (request.getAmount() <= 0 || request.getCardNumber() == null || request.getCardNumber().isEmpty()) {
            log.error("Invalid payment request");
            throw new IllegalArgumentException("Invalid input: Amount must be positive and card number must be provided");
        }

        String transactionId = UUID.randomUUID().toString();
        Transaction transaction = new Transaction(transactionId, request.getAmount(), "PENDING");
        transactionRepository.save(transaction);
        log.info("Transaction created with ID: {}", transactionId);

        try {
            GatewayResponse gatewayResponse = paymentGateway.process(
                    request.getCardNumber(),
                    request.getAmount()
            );

            if (!gatewayResponse.isSuccess()) {
                log.warn("Payment gateway rejected transaction: {}", transactionId);
                transaction.setStatus("FAILED");
                transactionRepository.save(transaction);
                throw new RuntimeException("Gateway error: Payment processing failed");
            }

            transaction.setStatus("SUCCESS");
            transactionRepository.save(transaction);
            log.info("Payment processed successfully - Transaction ID: {}", transactionId);

            return new PaymentResponse(transactionId, "SUCCESS");

        } catch (Exception e) {
            log.error("Error processing payment for transaction: {}", transactionId, e);
            transaction.setStatus("ERROR");
            transactionRepository.save(transaction);
            throw new RuntimeException("Server error: " + e.getMessage());
        }
    }
}
