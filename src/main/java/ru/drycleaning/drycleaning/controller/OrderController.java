
package ru.drycleaning.drycleaning.controller;

import ru.drycleaning.drycleaning.entity.User;
import ru.drycleaning.drycleaning.repository.UserRepository;
import ru.drycleaning.drycleaning.service.OrderService;
import ru.drycleaning.drycleaning.repository.ServiceRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;
    private final ServiceRepository serviceRepository;

    public OrderController(
            OrderService orderService,
            UserRepository userRepository,
            ServiceRepository serviceRepository) {
        this.orderService = orderService;
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
    }

    @GetMapping("/orders/new")
    public String newOrder(Model model) {
        model.addAttribute("services", serviceRepository.findByActiveTrue());
        return "order-form";
    }

    @PostMapping("/orders/create")
    public String createOrder(
            Authentication authentication,
            @RequestParam(required = false) String comment,
            @RequestParam(name = "serviceIds", required = false)
            List<Long> serviceIds,
            @RequestParam(name = "photo", required = false)
            MultipartFile photo,
            RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Пользователь не найден"));

        try {
            orderService.createOrder(user, comment, serviceIds, photo);

            redirectAttributes.addFlashAttribute(
                    "success", "Заказ успешно оформлен!");

            return "redirect:/profile";

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());

            return "redirect:/orders/new";
        }
    }
}
