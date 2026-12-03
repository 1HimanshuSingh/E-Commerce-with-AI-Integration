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
            p("Grey Mechanical Keyboard", "Hot-swappable mechanical keyboard, grey.", 109.0, "Electronics", "Keycraft", 4.7, 623)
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
        p.setImageUrl("https://picsum.photos/seed/" + name.replaceAll("\\s+", "") + "/400/300");
        return p;
    }
}