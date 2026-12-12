
package ru.drycleaning.drycleaning.service;

import ru.drycleaning.drycleaning.entity.Delivery;
import ru.drycleaning.drycleaning.entity.Order;
import ru.drycleaning.drycleaning.repository.DeliveryRepository;
import ru.drycleaning.drycleaning.repository.OrderRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final OrderRepository orderRepository;

    public DeliveryService(
            DeliveryRepository deliveryRepository,
            OrderRepository orderRepository) {
        this.deliveryRepository = deliveryRepository;
        this.orderRepository = orderRepository;
    }

    public Delivery createDelivery(
            Long orderId,
            String address,
            String phone,
            String deliveryType,
            String comment) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Заказ не найден"));

        if (deliveryRepository.existsByOrderId(orderId)) {
            throw new IllegalArgumentException(
                    "Для этого заказа доставка уже оформлена");
        }

        Delivery delivery = new Delivery();
        delivery.setOrder(order);
        delivery.setAddress(address);
        delivery.setPhone(phone);
        delivery.setDeliveryType(deliveryType);
        delivery.setComment(comment);
        delivery.setStatus("PENDING");
        delivery.setDeliveryDate(LocalDateTime.now());

        return deliveryRepository.save(delivery);
    }

    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAllByOrderByIdDesc();
    }
}
