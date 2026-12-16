package com.wsda.carts_orders.repository;

import com.wsda.carts_orders.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepo extends JpaRepository<Order, Long> {
    List<Order> findByUserIDOrderByOrderDateDesc(Long userID);
}
