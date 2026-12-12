
package ru.drycleaning.drycleaning.controller;

import ru.drycleaning.drycleaning.entity.Order;
import ru.drycleaning.drycleaning.repository.OrderRepository;
import ru.drycleaning.drycleaning.service.OrderService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Set;

@Controller
@RequestMapping("/employee/orders")
public class EmployeeOrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "ACCEPTED", "PROCESSING", "READY"
    );

    public EmployeeOrderController(
            OrderService orderService,
            OrderRepository orderRepository) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
    }

    @GetMapping
    public String orders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "employee/orders";
    }

    @PostMapping("/update/{id}")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        if (!ALLOWED_STATUSES.contains(status)) {
            redirectAttributes.addFlashAttribute(
                    "error", "Недопустимый статус заказа");
            return "redirect:/employee/orders";
        }

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Заказ не найден"));

        if ("CANCELLED".equals(order.getStatus())
                || "COMPLETED".equals(order.getStatus())) {
            redirectAttributes.addFlashAttribute(
                    "error", "Нельзя изменить завершённый или отменённый заказ");
            return "redirect:/employee/orders";
        }

        order.setStatus(status);
        orderRepository.save(order);

        redirectAttributes.addFlashAttribute(
                "success", "Статус заказа обновлён");

        return "redirect:/employee/orders";
    }

    @PostMapping("/price/{id}")
    public String updatePrice(
            @PathVariable Long id,
            @RequestParam BigDecimal newPrice,
            @RequestParam String reason,
            RedirectAttributes redirectAttributes) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Заказ не найден"));

        if ("CANCELLED".equals(order.getStatus())
                || "COMPLETED".equals(order.getStatus())) {
            redirectAttributes.addFlashAttribute(
                    "error", "Нельзя изменить стоимость этого заказа");
            return "redirect:/employee/orders";
        }

        if (newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            redirectAttributes.addFlashAttribute(
                    "error", "Стоимость должна быть больше нуля");
            return "redirect:/employee/orders";
        }

        if (reason == null || reason.isBlank()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Укажите причину изменения стоимости");
            return "redirect:/employee/orders";
        }

        if (reason.length() > 1000) {
            redirectAttributes.addFlashAttribute(
                    "error", "Причина не должна превышать 1000 символов");
            return "redirect:/employee/orders";
        }

        order.setTotalPrice(newPrice);
        order.setPriceChangeReason(reason.trim());

        orderRepository.save(order);

        redirectAttributes.addFlashAttribute(
                "success", "Стоимость заказа изменена");

        return "redirect:/employee/orders";
    }
}
