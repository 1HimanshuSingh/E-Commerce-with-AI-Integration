package com.himanshu.ecommerce.config;

import com.himanshu.ecommerce.catalog.Product;
import com.himanshu.ecommerce.catalog.ProductRepository;
import com.himanshu.ecommerce.inventory.Inventory;
import com.himanshu.ecommerce.inventory.InventoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository products;
    private final InventoryRepository inventory;

    public DataSeeder(ProductRepository products, InventoryRepository inventory) {
        this.products = products;
        this.inventory = inventory;
    }

    @Override
    public void run(String... args) {
        if (products.count() == 0) {
            products.saveAll(sampleProducts());
            products.findAll().forEach(p -> inventory.save(new Inventory(p.getId(), 25)));
        }
    }

    private List<Product> sampleProducts() {
        return List.of(
            p("Red Runner Sneakers", "Lightweight running shoes in crimson red.", 89.99, "Footwear", "Strider", 4.6, 214),
            p("Grey Hoodie", "Soft cotton pullover hoodie in slate grey.", 49.5, "Apparel", "Northline", 4.4, 98),
            p("Crimson Backpack", "Water-resistant daypack with red accents.", 74.0, "Bags", "Roam", 4.7, 143),
            p("Charcoal Wireless Earbuds", "Noise-isolating earbuds in charcoal.", 129.0, "Electronics", "Auralis", 4.3, 512),
            p("Red Quartz Watch", "Minimalist watch with a red dial.", 159.0, "Accessories", "Tempo", 4.5, 76),
            p("Grey Knit Beanie", "Warm ribbed beanie in heather grey.", 22.0, "Apparel", "Northline", 4.2, 64),
            p("Scarlet Coffee Maker", "Compact espresso machine in scarlet.", 199.0, "Home", "Brewly", 4.6, 321),
            p("Graphite Desk Lamp", "Adjustable LED desk lamp in graphite.", 39.99, "Home", "Lumen", 4.4, 187),
            p("Ruby Yoga Mat", "Non-slip yoga mat in ruby red.", 34.0, "Fitness", "Zenith", 4.8, 265),
            p("Slate Water Bottle", "Insulated steel bottle in slate grey.", 27.5, "Fitness", "Hydro", 4.5, 402),
            p("Red Leather Wallet", "Slim bifold wallet in red leather.", 59.0, "Accessories", "Carry", 4.3, 88),
            p("Grey Mechanical Keyboard", "Hot-swappable mechanical keyboard, grey.", 109.0, "Electronics", "Keycraft", 4.7, 623),
            p("Crimson Gaming Chair", "Ergonomic gaming chair in crimson red.", 249.0, "Furniture", "GameOn", 4.5, 198),
            p("Slate Laptop Stand", "Aluminium laptop stand in slate grey.", 45.0, "Accessories", "Ergo", 4.4, 156),
            p("Red Running Jacket", "Lightweight windbreaker in red.", 79.99, "Apparel", "Strider", 4.6, 134),
            p("Grey Smartwatch Band", "Silicone band in heather grey.", 19.99, "Accessories", "Tempo", 4.3, 289),
            p("Ruby Blender", "High-speed blender in ruby red.", 89.0, "Home", "Brewly", 4.5, 241),
            p("Charcoal Gaming Mouse", "RGB gaming mouse in charcoal.", 59.99, "Electronics", "Keycraft", 4.6, 412),
            p("Scarlet Throw Blanket", "Cozy fleece blanket in scarlet.", 39.0, "Home", "Comfort", 4.7, 176),
            p("Slate Resistance Bands", "Set of 5 resistance bands in slate grey.", 24.99, "Fitness", "Zenith", 4.4, 328),
            p("Red Sunglasses", "UV400 polarized sunglasses in red.", 49.0, "Accessories", "Shade", 4.5, 95),
            p("Grey Yoga Block", "EVA foam yoga block in grey.", 14.99, "Fitness", "Zenith", 4.3, 112),
            p("Crimson Tote Bag", "Canvas tote bag in crimson.", 29.99, "Bags", "Roam", 4.6, 203),
            p("Graphite Power Bank", "20000mAh power bank in graphite.", 39.99, "Electronics", "Auralis", 4.4, 356)
        );
    }

    private Product p(String name, String desc, double price, String cat, String brand, double rating, int reviews) {
        Product p = new Product();
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(price);
        p.setCategory(cat);
        p.setBrand(brand);
        p.setRating(rating);
        p.setReviewCount(reviews);
        p.setImageUrl(imageFor(cat, name));
        return p;
    }

    private String imageFor(String category, String name) {
        String id = switch (category) {
            case "Footwear" -> "1542291026-7eec264c27ff";
            case "Apparel" -> "1521572163474-6864f9cf17ab";
            case "Bags" -> "1553062407-98d2b685d580";
            case "Electronics" -> "1505740420928-5e560c06d30e";
            case "Accessories" -> "1523275335684-37898b6baf30";
            case "Home" -> "1505693416388-ac5ce068fe85";
            case "Fitness" -> "1518611012118-6786a9426010";
            case "Furniture" -> "1505691937233-8843b8c42c30";
            default -> "1505740420928-5e560c06d30e";
        };
        return "https://images.unsplash.com/photo-" + id + "?w=400&h=300&fit=crop&auto=format";
    }
}