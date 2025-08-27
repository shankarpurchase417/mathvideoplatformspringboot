package com.mathvideoplatform.payment.service;
import com.mathvideoplatform.payment.dto.OrderRequestDto;
import com.razorpay.RazorpayException;
import org.json.JSONObject;

public interface PaymentService {
    JSONObject createOrder(OrderRequestDto orderRequestDto) throws RazorpayException;
    
    boolean verifyPayment(JSONObject paymentData) throws RazorpayException;
}
