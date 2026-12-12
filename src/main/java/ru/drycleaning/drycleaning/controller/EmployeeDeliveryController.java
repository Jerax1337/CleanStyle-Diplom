
package ru.drycleaning.drycleaning.controller;

import ru.drycleaning.drycleaning.service.DeliveryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/employee/deliveries")
public class EmployeeDeliveryController {

    private final DeliveryService deliveryService;

    public EmployeeDeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @GetMapping
    public String deliveries(Model model) {
        model.addAttribute(
                "deliveries",
                deliveryService.getAllDeliveries()
        );

        return "employee/deliveries";
    }
}
