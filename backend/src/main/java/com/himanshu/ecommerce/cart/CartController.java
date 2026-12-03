package com.himanshu.ecommerce.cart;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@Tag(name = "Cart")
public class CartController {

    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    private String cartId(Authentication auth, @RequestHeader(value = "X-Cart-Id", required = false) String header) {
        if (auth != null) return auth.getName();
        return (header != null && !header.isBlank()) ? header : "guest";
    }

    @GetMapping
    @Operation(summary = "Get current cart")
    public List<CartItem> get(Authentication auth,
                              @RequestHeader(value = "X-Cart-Id", required = false) String header) {
        return service.get(cartId(auth, header));
    }

    @PostMapping("/items")
    @Operation(summary = "Add an item to the cart")
    public List<CartItem> add(Authentication auth,
                              @RequestHeader(value = "X-Cart-Id", required = false) String header,
                              @RequestParam String productId,
                              @RequestParam(defaultValue = "1") int qty) {
        return service.add(cartId(auth, header), productId, qty);
    }

    @PatchMapping("/items/{productId}")
    @Operation(summary = "Update item quantity")
    public List<CartItem> update(Authentication auth,
                                 @RequestHeader(value = "X-Cart-Id", required = false) String header,
                                 @PathVariable String productId,
                                 @RequestParam int qty) {
        return service.updateQty(cartId(auth, header), productId, qty);
    }

    @DeleteMapping("/items/{productId}")
    @Operation(summary = "Remove an item")
    public List<CartItem> remove(Authentication auth,
                                 @RequestHeader(value = "X-Cart-Id", required = false) String header,
                                 @PathVariable String productId) {
        return service.remove(cartId(auth, header), productId);
    }

    @DeleteMapping
    @Operation(summary = "Clear the cart")
    public List<CartItem> clear(Authentication auth,
                                @RequestHeader(value = "X-Cart-Id", required = false) String header) {
        return service.clear(cartId(auth, header));
    }
}