package com.himanshu.ecommerce.catalog;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> all() {
        return repository.findAll();
    }

    public Product byId(String id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    public List<Product> byCategory(String category) {
        return repository.findByCategory(category);
    }

    public List<Product> search(String q) {
        if (q == null || q.isBlank()) return repository.findAll();
        return repository.searchByNameRegex(q);
    }

    public List<String> categories() {
        return repository.findAll().stream().map(Product::getCategory).distinct().sorted().toList();
    }

    public Product create(Product p) {
        if (p.getId() == null) p.setId(null);
        return repository.save(p);
    }
}