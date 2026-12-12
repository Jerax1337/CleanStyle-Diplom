
package ru.drycleaning.drycleaning.controller;

import ru.drycleaning.drycleaning.entity.Order;
import ru.drycleaning.drycleaning.repository.OrderRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final OrderRepository orderRepository;

    public AdminOrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // Список заказов
    @GetMapping
    public String orders(Model model) {
        model.addAttribute(
                "orders",
                orderRepository.findAllByOrderByCreatedAtDesc()
        );

        return "admin/orders";
    }

    // Изменение статуса заказа
    @PostMapping("/update/{id}")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Заказ не найден")
                );

        order.setStatus(status);
        orderRepository.save(order);

        return "redirect:/admin/orders";
    }
}
