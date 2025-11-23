package com.example.system.controller;

import com.example.system.dtos.PaymentRequest;
import com.example.system.dtos.PaymentResponse;
import com.example.system.services.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

	private final PaymentService paymentService;

	@Autowired
	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	@PostMapping("/process")
	public ResponseEntity<PaymentResponse> processPayment(@RequestBody PaymentRequest paymentRequest) {
		PaymentResponse response = paymentService.processPayment(paymentRequest);
		return ResponseEntity.ok(response);
	}

	@GetMapping("/history/{studentId}")
	public ResponseEntity<List<PaymentResponse>> getPaymentHistory(@PathVariable Long studentId) {
		List<PaymentResponse> history = paymentService.getPaymentHistory(studentId);
		return ResponseEntity.ok(history);
	}
}
