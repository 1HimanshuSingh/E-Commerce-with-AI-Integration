package com.himanshu.ecommerce.payment;

import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StripeService {

    private final String webhookSecret;
    private final String currency;
    private final String successUrl;
    private final String cancelUrl;

    public StripeService(
            @Value("${app.stripe.api-key}") String apiKey,
            @Value("${app.stripe.webhook-secret}") String webhookSecret,
            @Value("${app.stripe.currency}") String currency,
            @Value("${app.stripe.success-url:http://localhost:5173/orders?success=1}") String successUrl,
            @Value("${app.stripe.cancel-url:http://localhost:5173/cart?canceled=1}") String cancelUrl) {
        Stripe.apiKey = apiKey;
        this.webhookSecret = webhookSecret;
        this.currency = currency;
        this.successUrl = successUrl;
        this.cancelUrl = cancelUrl;
    }

    public Session createCheckout(String orderId, List<LineItem> items) throws Exception {
        SessionCreateParams.Builder builder = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl + "&session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(cancelUrl)
                .putMetadata("orderId", orderId);

        for (LineItem li : items) {
            builder.addLineItem(SessionCreateParams.LineItem.builder()
                    .setQuantity((long) li.qty())
                    .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                            .setCurrency(currency)
                            .setUnitAmount((long) Math.round(li.price() * 100))
                            .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                    .setName(li.name())
                                    .build())
                            .build())
                    .build());
        }
        return Session.create(builder.build());
    }

    public Event constructEvent(String payload, String sigHeader) throws SignatureVerificationException {
        return Webhook.constructEvent(payload, sigHeader, webhookSecret);
    }

    public record LineItem(String name, double price, long qty) {}
}