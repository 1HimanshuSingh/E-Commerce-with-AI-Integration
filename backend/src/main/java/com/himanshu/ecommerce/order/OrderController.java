package com.himanshu.ecommerce.order;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List orders for the current user")
    public List<Order> mine(Authentication auth) {
        return service.forUser(auth.getName());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an order by id")
    public Order get(@PathVariable String id) {
        return service.byId(id);
    }
}