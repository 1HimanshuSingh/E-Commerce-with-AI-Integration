package com.himanshu.ecommerce.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, String> {

    Optional<Inventory> findByProductId(String productId);

    @Modifying
    @Query("update Inventory i set i.stock = i.stock - :qty where i.productId = :pid and i.stock >= :qty")
    int decrement(@Param("pid") String pid, @Param("qty") int qty);
}