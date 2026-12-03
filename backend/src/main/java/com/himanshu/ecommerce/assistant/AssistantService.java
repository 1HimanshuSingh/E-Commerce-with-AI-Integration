package com.himanshu.ecommerce.assistant;

import com.himanshu.ecommerce.catalog.Product;
import com.himanshu.ecommerce.catalog.ProductService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AssistantService {

    private final ChatClient chat;
    private final ProductService products;

    public AssistantService(ChatClient.Builder builder, ProductService products) {
        this.chat = builder.build();
        this.products = products;
    }

    public String chat(String message) {
        String catalog = products.all().stream()
                .map(p -> "- %s (%s) $%.2f: %s".formatted(p.getName(), p.getCategory(), p.getPrice(), p.getDescription()))
                .collect(Collectors.joining("\n"));

        String system = """
                You are the shopping assistant for an online store.
                Help customers find products, compare options, and answer questions.
                Use only the product catalog below. Be concise and friendly.
                CATALOG:
                %s
                """.formatted(catalog);

        try {
            return chat.prompt().system(system).user(message).call().content();
        } catch (Exception e) {
            return "The AI assistant is unavailable right now. Please browse the catalog instead.";
        }
    }

    public List<Product> quickPicks() {
        return products.all().stream().limit(4).toList();
    }
}