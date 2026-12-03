package com.himanshu.ecommerce.event;

import java.time.Instant;

public class BehaviorEvent {
    private String userId;
    private String productId;
    private String type; // VIEW, CART, PURCHASE
    private Instant at = Instant.now();

    public BehaviorEvent() {}

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Instant getAt() { return at; }
    public void setAt(Instant at) { this.at = at; }
}