
package ru.drycleaning.drycleaning.controller;

import ru.drycleaning.drycleaning.entity.User;
import ru.drycleaning.drycleaning.repository.UserRepository;
import ru.drycleaning.drycleaning.repository.OrderRepository;
import ru.drycleaning.drycleaning.service.DeliveryService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DeliveryController {

    private final DeliveryService deliveryService;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public DeliveryController(
            DeliveryService deliveryService,
            UserRepository userRepository,
            OrderRepository orderRepository) {
        this.deliveryService = deliveryService;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @GetMapping("/delivery/new")
    public String newDelivery(
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Пользователь не найден"));

        model.addAttribute(
                "orders",
                orderRepository.findByUserOrderByCreatedAtDesc(user)
        );

        return "delivery-form";
    }

    @PostMapping("/delivery/create")
    public String createDelivery(
            Authentication authentication,
            @RequestParam Long orderId,
            @RequestParam String address,
            @RequestParam String phone,
            @RequestParam String deliveryType,
            @RequestParam(required = false) String comment,
            RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Пользователь не найден"));

        var order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Заказ не найден"));

        if (!order.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Нет доступа к этому заказу");
        }

        if (!"READY".equals(order.getStatus())) {
            redirectAttributes.addFlashAttribute(
                    "error", "Доставка доступна только для готовых заказов");
            return "redirect:/delivery/new";
        }

        try {
            deliveryService.createDelivery(
                    orderId, address, phone, deliveryType, comment
            );

            redirectAttributes.addFlashAttribute(
                    "success", "Заявка на доставку создана");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());
        }

        return "redirect:/profile";
    }
}
