
package ru.drycleaning.drycleaning.controller;

import ru.drycleaning.drycleaning.entity.Order;
import ru.drycleaning.drycleaning.repository.OrderRepository;
import ru.drycleaning.drycleaning.repository.UserRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/admin/reports")
public class AdminReportController {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public AdminReportController(
            OrderRepository orderRepository,
            UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String reports(Model model) {

        List<Order> orders =
                orderRepository.findAllByOrderByCreatedAtDesc();

        long totalOrders = orders.size();

        long completedOrders = orders.stream()
                .filter(order -> "COMPLETED".equals(order.getStatus()))
                .count();

        long cancelledOrders = orders.stream()
                .filter(order -> "CANCELLED".equals(order.getStatus()))
                .count();

        BigDecimal revenue = orders.stream()
                .filter(order -> "COMPLETED".equals(order.getStatus()))
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long clients = userRepository.findAll().stream()
                .filter(user -> "CLIENT".equals(user.getRole()))
                .count();

        long newOrders = countByStatus(orders, "NEW");
        long acceptedOrders = countByStatus(orders, "ACCEPTED");
        long processingOrders = countByStatus(orders, "PROCESSING");
        long readyOrders = countByStatus(orders, "READY");

        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("completedOrders", completedOrders);
        model.addAttribute("cancelledOrders", cancelledOrders);
        model.addAttribute("revenue", revenue);
        model.addAttribute("clients", clients);

        model.addAttribute("newOrders", newOrders);
        model.addAttribute("acceptedOrders", acceptedOrders);
        model.addAttribute("processingOrders", processingOrders);
        model.addAttribute("readyOrders", readyOrders);

        return "admin/reports";
    }

    private long countByStatus(List<Order> orders, String status) {
        return orders.stream()
                .filter(order -> status.equals(order.getStatus()))
                .count();
    }
}
