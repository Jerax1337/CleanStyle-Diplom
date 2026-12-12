
package ru.drycleaning.drycleaning.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ru.drycleaning.drycleaning.repository.UserRepository;
import ru.drycleaning.drycleaning.service.OrderService;

@Controller
public class ClientController {

    private final UserRepository userRepository;
    private final OrderService orderService;

    public ClientController(
            UserRepository userRepository,
            OrderService orderService) {
        this.userRepository = userRepository;
        this.orderService = orderService;
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {

        var user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Пользователь не найден"));

        model.addAttribute("user", user);
        model.addAttribute("orders", orderService.getUserOrders(user));

        return "profile";
    }

    @PostMapping("/orders/cancel/{id}")
    public String cancelOrder(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        var user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Пользователь не найден"));

        try {
            orderService.cancelOrder(id, user);
            redirectAttributes.addFlashAttribute(
                    "success", "Заказ отменён");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());
        }

        return "redirect:/profile";
    }
}
