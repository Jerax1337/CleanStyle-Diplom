
package ru.drycleaning.drycleaning.repository;

import ru.drycleaning.drycleaning.entity.Delivery;
import ru.drycleaning.drycleaning.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    List<Delivery> findAllByOrderByIdDesc();

    List<Delivery> findByCourierOrderByIdDesc(User courier);

    boolean existsByOrderId(Long orderId);
}
