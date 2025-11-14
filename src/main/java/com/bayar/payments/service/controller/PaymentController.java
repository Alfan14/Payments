package com.bayar.payments.service.controller;


import com.bayar.payments.service.dto.PaymentRequest;
import com.bayar.payments.service.dto.PaymentResponse;
import com.bayar.payments.service.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/process")
    public ResponseEntity<PaymentResponse> processPayment(@RequestBody PaymentRequest request) {
        log.info("Received payment request - Amount: ${}", request.getAmount());

        try {
            PaymentResponse response = paymentService.processPayment(request);
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            log.warn("Validation error: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new PaymentResponse(null, "FAILED: " + e.getMessage()));

        } catch (RuntimeException e) {
            log.error("Processing error: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(new PaymentResponse(null, "ERROR: " + e.getMessage()));
        }
    }
}
