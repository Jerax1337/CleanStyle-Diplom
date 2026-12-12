
package ru.drycleaning.drycleaning.service;

import ru.drycleaning.drycleaning.entity.Order;
import ru.drycleaning.drycleaning.entity.OrderItem;
import ru.drycleaning.drycleaning.entity.User;
import ru.drycleaning.drycleaning.entity.Discount;

import ru.drycleaning.drycleaning.repository.OrderRepository;
import ru.drycleaning.drycleaning.repository.ServiceRepository;
import ru.drycleaning.drycleaning.repository.DiscountRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ServiceRepository serviceRepository;
    private final DiscountRepository discountRepository;
    private final FileStorageService fileStorageService;

    public OrderService(
            OrderRepository orderRepository,
            ServiceRepository serviceRepository,
            DiscountRepository discountRepository,
            FileStorageService fileStorageService) {

        this.orderRepository = orderRepository;
        this.serviceRepository = serviceRepository;
        this.discountRepository = discountRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public Order createOrder(
            User user,
            String comment,
            List<Long> serviceIds,
            MultipartFile photo) {

        if (serviceIds == null || serviceIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Выберите хотя бы одну услугу");
        }

        Order order = new Order();
        order.setUser(user);
        order.setComment(comment);
        order.setStatus("NEW");

        BigDecimal total = BigDecimal.ZERO;

        for (Long serviceId : serviceIds) {

            ru.drycleaning.drycleaning.entity.Service selectedService =
                    serviceRepository.findById(serviceId)
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "Услуга не найдена"));

            if (!selectedService.isActive()) {
                throw new IllegalArgumentException(
                        "Услуга недоступна");
            }

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setService(selectedService);
            item.setQuantity(1);
            item.setPrice(selectedService.getPrice());
            item.setSubtotal(selectedService.getPrice());

            order.getItems().add(item);
            total = total.add(item.getSubtotal());
        }

        // Поиск максимальной действующей скидки
        LocalDate today = LocalDate.now();

        BigDecimal maxDiscount = discountRepository.findAll()
                .stream()
                .filter(Discount::isActive)
                .filter(discount ->
                        !today.isBefore(discount.getStartDate())
                                && !today.isAfter(discount.getEndDate()))
                .map(Discount::getPercentage)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        // Применение скидки
        if (maxDiscount.compareTo(BigDecimal.ZERO) > 0) {

            BigDecimal discountAmount = total
                    .multiply(maxDiscount)
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

            total = total.subtract(discountAmount);
        }

        order.setTotalPrice(total);

        String photoPath = fileStorageService.savePhoto(photo);
        order.setPhotoPath(photoPath);

        return orderRepository.save(order);
    }

    public List<Order> getUserOrders(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public void cancelOrder(Long orderId, User user) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Заказ не найден"));

        if (!order.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException(
                    "Нет доступа к этому заказу");
        }

        if (!"NEW".equals(order.getStatus())
                && !"ACCEPTED".equals(order.getStatus())) {

            throw new IllegalArgumentException(
                    "Отмена невозможна: заказ уже передан в обработку");
        }

        order.setStatus("CANCELLED");
        orderRepository.save(order);
    }
}
