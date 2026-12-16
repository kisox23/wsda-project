package com.wsda.carts_orders.repository;

import com.wsda.carts_orders.model.CartElement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CartElementRepo extends JpaRepository<CartElement, Long> {
    List<CartElement> findByUserID(Long userID);
    Optional<CartElement> findByUserIDAndProductID(Long userID, Long productID);
    void deleteByUserID(Long userID);
}
