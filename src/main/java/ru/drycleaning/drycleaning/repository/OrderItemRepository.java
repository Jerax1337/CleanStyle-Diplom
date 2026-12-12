
package ru.drycleaning.drycleaning.repository;

import ru.drycleaning.drycleaning.entity.Order;
import ru.drycleaning.drycleaning.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrder(Order order);
}
