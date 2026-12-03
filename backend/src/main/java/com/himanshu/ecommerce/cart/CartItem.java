package com.himanshu.ecommerce.cart;

public class CartItem {
    private String productId;
    private String name;
    private double price;
    private int qty;
    private String imageUrl;

    public CartItem() {}

    public CartItem(String productId, String name, double price, int qty, String imageUrl) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.qty = qty;
        this.imageUrl = imageUrl;
    }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}