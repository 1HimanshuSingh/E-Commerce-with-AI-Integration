package com.himanshu.ecommerce.payment;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RazorpayService {

    private final RazorpayClient client;
    private final String webhookSecret;
    private final String currency;
    private final String successUrl;
    private final String cancelUrl;

    public RazorpayService(
            @Value("${app.razorpay.key-id}") String keyId,
            @Value("${app.razorpay.key-secret}") String keySecret,
            @Value("${app.razorpay.webhook-secret}") String webhookSecret,
            @Value("${app.razorpay.currency}") String currency,
            @Value("${app.razorpay.success-url:http://localhost:5173/orders?success=1}") String successUrl,
            @Value("${app.razorpay.cancel-url:http://localhost:5173/cart?canceled=1}") String cancelUrl) throws RazorpayException {
        this.client = new RazorpayClient(keyId, keySecret);
        this.webhookSecret = webhookSecret;
        this.currency = currency;
        this.successUrl = successUrl;
        this.cancelUrl = cancelUrl;
    }

    public Order createOrder(String orderId, List<LineItem> items) throws RazorpayException {
        int amountPaise = items.stream()
                .mapToInt(li -> (int) Math.round(li.price() * li.qty() * 100))
                .sum();

        com.razorpay.Order order = new com.razorpay.Order();
        order.put("amount", amountPaise);
        order.put("currency", currency);
        order.put("receipt", orderId);
        order.put("payment_capture", 1);
        order.put("notes", new org.json.JSONObject().put("orderId", orderId));

        return client.Orders.create(order.toJson());
    }

    public boolean verifyWebhookSignature(String payload, String signature) {
        try {
            return com.razorpay.Utils.verifyWebhookSignature(payload, signature, webhookSecret);
        } catch (RazorpayException e) {
            return false;
        }
    }

    public record LineItem(String name, double price, long qty) {}
}