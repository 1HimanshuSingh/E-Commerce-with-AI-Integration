package com.himanshu.ecommerce.payment;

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
    private final RazorpayService razorpay;

    public PaymentController(OrderService orders, RazorpayService razorpay) {
        this.orders = orders;
        this.razorpay = razorpay;
    }

    @PostMapping("/checkout")
    @Operation(summary = "Create a Razorpay Order from the cart")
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
    @Operation(summary = "Razorpay webhook endpoint")
    public ResponseEntity<String> webhook(@RequestBody String payload,
                                          @RequestHeader("X-Razorpay-Signature") String signature) {
        try {
            if (!razorpay.verifyWebhookSignature(payload, signature)) {
                return ResponseEntity.badRequest().body("Invalid signature");
            }

            org.json.JSONObject json = new org.json.JSONObject(payload);
            String event = json.getString("event");
            org.json.JSONObject payment = json.getJSONObject("payload")
                    .getJSONObject("payment")
                    .getJSONObject("entity");

            String orderId = payment.getString("order_id");
            boolean paid = "payment.captured".equals(event);

            if ("payment.captured".equals(event) || "payment.failed".equals(event)) {
                orders.handleWebhook(orderId, paid);
            }
            return ResponseEntity.ok("received");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("webhook error: " + e.getMessage());
        }
    }

    @GetMapping("/key")
    @Operation(summary = "Get Razorpay key ID for frontend")
    public ResponseEntity<String> getKeyId() {
        return ResponseEntity.ok(System.getenv().getOrDefault("RAZORPAY_KEY_ID", "rzp_test_dummy"));
    }
}