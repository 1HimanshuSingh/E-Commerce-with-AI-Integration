package com.himanshu.ecommerce.recommendation;

import com.himanshu.ecommerce.catalog.Product;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@Tag(name = "Recommendations")
public class RecommendationController {

    private final RecommendationService service;

    public RecommendationController(RecommendationService service) {
        this.service = service;
    }

    @GetMapping("/for-you")
    @Operation(summary = "Personalized recommendations for the current user")
    public List<Product> forYou(Authentication auth) {
        String uid = auth != null ? auth.getName() : "guest";
        return service.forYou(uid);
    }

    @GetMapping("/also-buy/{productId}")
    @Operation(summary = "Customers also buy")
    public List<Product> alsoBuy(@PathVariable String productId) {
        return service.alsoBuy(productId);
    }

    @GetMapping("/similar/{productId}")
    @Operation(summary = "Similar products")
    public List<Product> similar(@PathVariable String productId) {
        return service.similar(productId);
    }
}