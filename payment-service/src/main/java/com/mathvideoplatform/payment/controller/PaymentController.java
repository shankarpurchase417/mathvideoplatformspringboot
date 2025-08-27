package com.mathvideoplatform.payment.controller;


import com.mathvideoplatform.payment.dto.OrderRequestDto;
import com.mathvideoplatform.payment.service.PaymentService;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create_order")
    public ResponseEntity<String> createOrder(@RequestBody OrderRequestDto orderRequestDto) {
        try {
            JSONObject order = paymentService.createOrder(orderRequestDto);
            return new ResponseEntity<>(order.toString(), HttpStatus.CREATED);
        } catch (RazorpayException e) {
            return new ResponseEntity<>("Error creating Razorpay order: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(@RequestBody String paymentResponse) {
        try {
            JSONObject paymentData = new JSONObject(paymentResponse);
            boolean isVerified = paymentService.verifyPayment(paymentData);
            
            if (isVerified) {
                return new ResponseEntity<>("Payment verified successfully.", HttpStatus.OK);
            } else {
                return new ResponseEntity<>("Payment verification failed.", HttpStatus.BAD_REQUEST);
            }
        } catch (RazorpayException e) {
            return new ResponseEntity<>("Error verifying payment: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
