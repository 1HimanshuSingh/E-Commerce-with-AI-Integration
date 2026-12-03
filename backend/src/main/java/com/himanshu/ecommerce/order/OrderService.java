package com.himanshu.ecommerce.order;

import com.himanshu.ecommerce.cart.CartItem;
import com.himanshu.ecommerce.cart.CartService;
import com.himanshu.ecommerce.inventory.InventoryService;
import com.himanshu.ecommerce.payment.StripeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final CartService carts;
    private final InventoryService inventory;
    private final OrderRepository orders;
    private final StripeService stripe;

    public OrderService(CartService carts, InventoryService inventory,
                        OrderRepository orders, StripeService stripe) {
        this.carts = carts;
        this.inventory = inventory;
        this.orders = orders;
        this.stripe = stripe;
    }

    @Transactional
    public CheckoutResult checkout(String cartId, String userId, String email) {
        List<CartItem> items = carts.get(cartId);
        if (items.isEmpty()) throw new RuntimeException("Cart is empty");

        Order order = new Order();
        order.setUserId(userId);
        order.setEmail(email);
        double total = 0;
        for (CartItem ci : items) {
            inventory.reserve(ci.getProductId(), ci.getQty());
            order.getItems().add(new OrderItem(ci.getProductId(), ci.getName(), ci.getPrice(), ci.getQty()));
            total += ci.getPrice() * ci.getQty();
        }
        order.setTotal(total);
        orders.save(order);

        try {
            List<StripeService.LineItem> lineItems = items.stream()
                    .map(ci -> new StripeService.LineItem(ci.getName(), ci.getPrice(), (long) ci.getQty()))
                    .toList();
            var session = stripe.createCheckout(order.getId(), lineItems);
            order.setStripeSessionId(session.getId());
            orders.save(order);
            carts.clear(cartId);
            return new CheckoutResult(order.getId(), session.getId(), session.getUrl());
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Stripe session: " + e.getMessage(), e);
        }
    }

    @Transactional
    public void handleWebhook(String sessionId, boolean paid) {
        orders.findByStripeSessionId(sessionId).ifPresent(o -> {
            o.setStatus(paid ? "PAID" : "FAILED");
            orders.save(o);
        });
    }

    public List<Order> forUser(String userId) {
        return orders.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Order byId(String id) {
        return orders.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public record CheckoutResult(String orderId, String sessionId, String url) {}
}