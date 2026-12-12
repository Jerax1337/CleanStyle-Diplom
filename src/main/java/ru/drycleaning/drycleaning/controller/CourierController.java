
package ru.drycleaning.drycleaning.controller;

import ru.drycleaning.drycleaning.entity.User;
import ru.drycleaning.drycleaning.repository.DeliveryRepository;
import ru.drycleaning.drycleaning.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/courier")
public class CourierController {

    private final DeliveryRepository deliveryRepository;
    private final UserRepository userRepository;

    public CourierController(
            DeliveryRepository deliveryRepository,
            UserRepository userRepository) {
        this.deliveryRepository = deliveryRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/deliveries")
    public String deliveries(
            Authentication authentication,
            Model model) {

        User courier = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Пользователь не найден"));

        model.addAttribute(
                "deliveries",
                deliveryRepository.findByCourierOrderByIdDesc(courier)
        );

        return "courier/deliveries";
    }

    @PostMapping("/deliveries/complete/{id}")
    public String completeDelivery(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User courier = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Пользователь не найден"));

        var delivery = deliveryRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Доставка не найдена"));

        if (delivery.getCourier() == null
                || !delivery.getCourier().getId().equals(courier.getId())) {
            throw new IllegalArgumentException("Нет доступа к этой доставке");
        }

        delivery.setStatus("DELIVERED");
        deliveryRepository.save(delivery);

        redirectAttributes.addFlashAttribute(
                "success", "Доставка отмечена как выполненная");

        return "redirect:/courier/deliveries";
    }
}
