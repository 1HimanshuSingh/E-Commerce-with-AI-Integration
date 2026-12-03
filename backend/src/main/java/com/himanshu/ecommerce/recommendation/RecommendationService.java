package com.himanshu.ecommerce.recommendation;

import com.himanshu.ecommerce.catalog.Product;
import com.himanshu.ecommerce.catalog.ProductService;
import com.himanshu.ecommerce.event.EventService;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final EventService events;
    private final ProductService products;
    private final ObjectProvider<VectorStore> vectorStoreProvider;

    public RecommendationService(EventService events, ProductService products,
                                 ObjectProvider<VectorStore> vectorStoreProvider) {
        this.events = events;
        this.products = products;
        this.vectorStoreProvider = vectorStoreProvider;
    }

    public List<Product> forYou(String userId) {
        Set<String> history = new LinkedHashSet<>();
        history.addAll(events.userHistory(userId, false));
        history.addAll(events.userHistory(userId, true));

        Map<String, Double> scores = new HashMap<>();
        for (String h : history) {
            for (String n : events.alsoBuy(h)) {
                scores.merge(n, 1.0, Double::sum);
            }
        }
        List<String> ranked = scores.entrySet().stream()
                .filter(e -> !history.contains(e.getKey()))
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(12).map(Map.Entry::getKey).collect(Collectors.toList());

        List<Product> result = ranked.stream().map(id -> {
            try { return products.byId(id); } catch (Exception e) { return null; }
        }).filter(Objects::nonNull).collect(Collectors.toList());

        if (result.size() < 6) {
            for (Product p : products.all()) {
                if (result.size() >= 12) break;
                if (result.stream().noneMatch(r -> r.getId().equals(p.getId()))) result.add(p);
            }
        }
        return result;
    }

    public List<Product> alsoBuy(String productId) {
        List<String> ids = events.alsoBuy(productId);
        List<Product> result = ids.stream().map(id -> {
            try { return products.byId(id); } catch (Exception e) { return null; }
        }).filter(Objects::nonNull).collect(Collectors.toList());
        if (result.isEmpty()) result = similarByVector(productId);
        return result;
    }

    public List<Product> similar(String productId) {
        List<Product> byVector = similarByVector(productId);
        if (!byVector.isEmpty()) return byVector;
        Product base = products.byId(productId);
        return products.byCategory(base.getCategory()).stream()
                .filter(p -> !p.getId().equals(productId)).limit(12).collect(Collectors.toList());
    }

    private List<Product> similarByVector(String productId) {
        VectorStore store = vectorStoreProvider.getIfAvailable();
        if (store == null) return Collections.emptyList();
        try {
            Product base = products.byId(productId);
            List<Document> docs = store.similaritySearch(SearchRequest.builder()
                    .query(base.getName() + " " + base.getDescription())
                    .topK(12).build());
            return docs.stream()
                    .map(d -> d.getMetadata().get("productId"))
                    .filter(Objects::nonNull)
                    .map(String::valueOf)
                    .filter(id -> !id.equals(productId))
                    .distinct().limit(12)
                    .map(id -> { try { return products.byId(id); } catch (Exception e) { return null; } })
                    .filter(Objects::nonNull).collect(Collectors.toList());
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}