package com.himanshu.ecommerce.catalog;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/catalog")
@Tag(name = "Catalog")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping("/products")
    @Operation(summary = "List or search products")
    public List<Product> list(@RequestParam(required = false) String q,
                              @RequestParam(required = false) String category) {
        if (category != null && !category.isBlank()) return service.byCategory(category);
        return service.search(q);
    }

    @GetMapping("/products/{id}")
    @Operation(summary = "Get a product by id")
    public Product get(@PathVariable String id) {
        return service.byId(id);
    }

    @GetMapping("/categories")
    @Operation(summary = "List categories")
    public List<String> categories() {
        return service.categories();
    }

    @PostMapping("/products")
    @Operation(summary = "Create a product")
    public Product create(@RequestBody Product product) {
        return service.create(product);
    }
}