package com.bayar.payments.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {  // Changed from PaymentServiceApplication
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}