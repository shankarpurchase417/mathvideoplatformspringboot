package com.mathvideoplatform.payment.serviceimpl;

import com.mathvideoplatform.payment.dto.OrderRequestDto;
import com.mathvideoplatform.payment.entity.Transaction;
import com.mathvideoplatform.payment.repository.TransactionRepository;
import com.mathvideoplatform.payment.service.PaymentService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils; // Import Utils class
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    @Value("${user.service.url}")
    private String userServiceUrl;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private TransactionRepository transactionRepository;

    @Override
    public JSONObject createOrder(OrderRequestDto orderRequestDto) throws RazorpayException {
        RazorpayClient razorpayClient = new RazorpayClient(keyId, keySecret);
        
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", orderRequestDto.getAmount() * 100);
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "txn_" + System.currentTimeMillis());

        Order order = razorpayClient.orders.create(orderRequest);

        // Transaction table mein entry karen
        Transaction transaction = new Transaction();
        transaction.setUserId(orderRequestDto.getUserId());
        transaction.setCourseId(orderRequestDto.getCourseId());
        transaction.setRazorpayOrderId(order.get("id"));
        transaction.setAmount(orderRequestDto.getAmount());
        transaction.setStatus("CREATED");
        transactionRepository.save(transaction);
        
        return new JSONObject(order.toString());
    }

    @Override
    public boolean verifyPayment(JSONObject paymentData) throws RazorpayException {
        String orderId = paymentData.getString("razorpay_order_id");
        String paymentId = paymentData.getString("razorpay_payment_id");
        String signature = paymentData.getString("razorpay_signature");
        
        JSONObject options = new JSONObject();
        options.put("razorpay_order_id", orderId);
        options.put("razorpay_payment_id", paymentId);
        options.put("razorpay_signature", signature);
        
        boolean isVerified = Utils.verifyPaymentSignature(options, keySecret);
        
        if (isVerified) {
            // Payment verified successfully
            Transaction transaction = transactionRepository.findByRazorpayOrderId(orderId);
            transaction.setRazorpayPaymentId(paymentId);
            transaction.setStatus("SUCCESS");
            transactionRepository.save(transaction);
        }
        
        return isVerified;
    }
}
