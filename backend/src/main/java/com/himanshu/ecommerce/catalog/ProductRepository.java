package com.himanshu.ecommerce.catalog;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface ProductRepository extends MongoRepository<Product, String> {

    List<Product> findByCategory(String category);

    @Query("{ 'name' : { $regex : ?0, $options : 'i' } }")
    List<Product> searchByNameRegex(String q);

    List<Product> findTop12ByOrderByRatingDesc();
}