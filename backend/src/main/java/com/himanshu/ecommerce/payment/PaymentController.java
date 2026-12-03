package com.himanshu.ecommerce.payment;

import com.stripe.model.Event;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.himanshu.ecommerce.order.OrderService;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments")
public class PaymentController {

    private final OrderService orders;
    private final StripeService stripe;

    public PaymentController(OrderService orders, StripeService stripe) {
        this.orders = orders;
        this.stripe = stripe;
    }

    @PostMapping("/checkout")
    @Operation(summary = "Create a Stripe Checkout session from the cart")
    public OrderService.CheckoutResult checkout(
            Authentication auth,
            @RequestHeader(value = "X-Cart-Id", required = false) String header,
            @RequestParam(required = false) String cartId) {

        String resolvedCart = cartId;
        if (resolvedCart == null) {
            resolvedCart = (auth != null) ? auth.getName()
                    : (header != null && !header.isBlank() ? header : "guest");
        }
        String userId = auth != null ? auth.getName() : null;
        String email = auth != null ? auth.getName() : "guest@example.com";
        return orders.checkout(resolvedCart, userId, email);
    }

    @PostMapping("/webhook")
    @Operation(summary = "Stripe webhook endpoint")
    public ResponseEntity<String> webhook(@RequestBody String payload,
                                          @RequestHeader("Stripe-Signature") String sig) {
        try {
            Event event = stripe.constructEvent(payload, sig);
            String type = event.getType();
            if ("checkout.session.completed".equals(type) || "checkout.session.expired".equals(type)) {
                boolean paid = "checkout.session.completed".equals(type);
                event.getDataObjectDeserializer().getObject().ifPresent(obj -> {
                    if (obj instanceof com.stripe.model.checkout.Session s) {
                        orders.handleWebhook(s.getId(), paid);
                    }
                });
            }
            return ResponseEntity.ok("received");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("webhook error: " + e.getMessage());
        }
    }
}