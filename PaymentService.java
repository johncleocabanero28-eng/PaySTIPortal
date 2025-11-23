package com.example.system.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.system.dtos.PaymentRequest;
import com.example.system.dtos.PaymentResponse;

@Service
public class PaymentService {
    private final List<PaymentResponse> paymentHistory = new ArrayList<>();

    public PaymentResponse processPayment(PaymentRequest request) {
        PaymentResponse response = new PaymentResponse();
        response.setAmount(request.getAmount());
        response.setSuccess(true);
        response.setMessage("Payment processed successfully");
        paymentHistory.add(response);
        return response;
    }

    public List<PaymentResponse> getPaymentHistory(Long studentId) {
        // For demo, return all payments. In real app, filter by studentId.
        return new ArrayList<>(paymentHistory);
    }
}
