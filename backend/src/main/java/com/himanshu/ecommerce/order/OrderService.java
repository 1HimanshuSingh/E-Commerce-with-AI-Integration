package com.himanshu.ecommerce.order;

import com.himanshu.ecommerce.cart.CartItem;
import com.himanshu.ecommerce.cart.CartService;
import com.himanshu.ecommerce.inventory.InventoryService;
import com.himanshu.ecommerce.payment.RazorpayService;
import com.razorpay.Order as RazorpayOrder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final CartService carts;
    private final InventoryService inventory;
    private final OrderRepository orders;
    private final RazorpayService razorpay;

    public OrderService(CartService carts, InventoryService inventory,
                        OrderRepository orders, RazorpayService razorpay) {
        this.carts = carts;
        this.inventory = inventory;
        this.orders = orders;
        this.razorpay = razorpay;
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
            List<RazorpayService.LineItem> lineItems = items.stream()
                    .map(ci -> new RazorpayService.LineItem(ci.getName(), ci.getPrice(), (long) ci.getQty()))
                    .toList();
            RazorpayOrder rzOrder = razorpay.createOrder(order.getId(), lineItems);
            order.setRazorpayOrderId(rzOrder.get("id"));
            orders.save(order);
            carts.clear(cartId);
            return new CheckoutResult(order.getId(), rzOrder.get("id"), rzOrder.get("amount").toString());
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Razorpay order: " + e.getMessage(), e);
        }
    }

    @Transactional
    public void handleWebhook(String orderId, boolean paid) {
        orders.findByRazorpayOrderId(orderId).ifPresent(o -> {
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