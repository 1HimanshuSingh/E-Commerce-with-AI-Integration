package com.himanshu.ecommerce.cart;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import com.himanshu.ecommerce.catalog.Product;
import com.himanshu.ecommerce.catalog.ProductService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

    private static final String KEY_PREFIX = "cart:";
    private static final TypeReference<List<CartItem>> LIST_TYPE = new TypeReference<>() {};

    private final RedisTemplate<String, String> redis;
    private final ObjectMapper mapper;
    private final ProductService products;

    public CartService(@Qualifier("redisTemplate") RedisTemplate<String, String> redis, ObjectMapper mapper, ProductService products) {
        this.redis = redis;
        this.mapper = mapper;
        this.products = products;
    }

    public List<CartItem> get(String cartId) {
        String raw = redis.opsForValue().get(KEY_PREFIX + cartId);
        if (raw == null) return new ArrayList<>();
        try {
            return mapper.readValue(raw, LIST_TYPE);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public List<CartItem> add(String cartId, String productId, int qty) {
        Product p = products.byId(productId);
        List<CartItem> items = get(cartId);
        CartItem existing = items.stream().filter(i -> i.getProductId().equals(productId)).findFirst().orElse(null);
        if (existing != null) {
            existing.setQty(existing.getQty() + qty);
        } else {
            items.add(new CartItem(p.getId(), p.getName(), p.getPrice(), qty, p.getImageUrl()));
        }
        save(cartId, items);
        return items;
    }

    public List<CartItem> updateQty(String cartId, String productId, int qty) {
        List<CartItem> items = get(cartId);
        items.stream().filter(i -> i.getProductId().equals(productId)).findFirst()
                .ifPresent(i -> i.setQty(qty));
        save(cartId, items);
        return items;
    }

    public List<CartItem> remove(String cartId, String productId) {
        List<CartItem> items = get(cartId);
        items.removeIf(i -> i.getProductId().equals(productId));
        save(cartId, items);
        return items;
    }

    public List<CartItem> clear(String cartId) {
        redis.delete(KEY_PREFIX + cartId);
        return new ArrayList<>();
    }

    public void save(String cartId, List<CartItem> items) {
        try {
            redis.opsForValue().set(KEY_PREFIX + cartId, mapper.writeValueAsString(items));
        } catch (Exception e) {
            throw new RuntimeException("Failed to persist cart", e);
        }
    }
}