
package ru.drycleaning.drycleaning.controller;

import ru.drycleaning.drycleaning.entity.Delivery;
import ru.drycleaning.drycleaning.repository.DeliveryRepository;
import ru.drycleaning.drycleaning.repository.UserRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/deliveries")
public class AdminDeliveryController {

    private final DeliveryRepository deliveryRepository;
    private final UserRepository userRepository;

    public AdminDeliveryController(
            DeliveryRepository deliveryRepository,
            UserRepository userRepository) {
        this.deliveryRepository = deliveryRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String deliveries(Model model) {

        model.addAttribute(
                "deliveries",
                deliveryRepository.findAllByOrderByIdDesc()
        );

        model.addAttribute(
                "couriers",
                userRepository.findAll().stream()
                        .filter(user -> "COURIER".equals(user.getRole())
                                && user.isActive())
                        .toList()
        );

        return "admin/deliveries";
    }

    @PostMapping("/update/{id}")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        Delivery delivery = deliveryRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Доставка не найдена"));

        delivery.setStatus(status);
        deliveryRepository.save(delivery);

        redirectAttributes.addFlashAttribute(
                "success", "Статус доставки обновлён");

        return "redirect:/admin/deliveries";
    }

    @PostMapping("/assign/{id}")
    public String assignCourier(
            @PathVariable Long id,
            @RequestParam Long courierId,
            RedirectAttributes redirectAttributes) {

        Delivery delivery = deliveryRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Доставка не найдена"));

        var courier = userRepository.findById(courierId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Курьер не найден"));

        if (!"COURIER".equals(courier.getRole()) || !courier.isActive()) {
            throw new IllegalArgumentException("Выбранный пользователь не является активным курьером");
        }

        delivery.setCourier(courier);
        delivery.setStatus("ASSIGNED");

        deliveryRepository.save(delivery);

        redirectAttributes.addFlashAttribute(
                "success", "Курьер назначен");

        return "redirect:/admin/deliveries";
    }
}
