
package ru.drycleaning.drycleaning.controller;

import ru.drycleaning.drycleaning.entity.ReceptionRecord;
import ru.drycleaning.drycleaning.repository.OrderRepository;
import ru.drycleaning.drycleaning.repository.ReceptionRecordRepository;
import ru.drycleaning.drycleaning.repository.UserRepository;
import ru.drycleaning.drycleaning.service.FileStorageService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/employee/reception")
public class ReceptionController {

    private final OrderRepository orderRepository;
    private final ReceptionRecordRepository receptionRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public ReceptionController(
            OrderRepository orderRepository,
            ReceptionRecordRepository receptionRepository,
            UserRepository userRepository,
            FileStorageService fileStorageService) {
        this.orderRepository = orderRepository;
        this.receptionRepository = receptionRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/{orderId}")
    public String receptionForm(
            @PathVariable Long orderId,
            Model model) {

        var order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Заказ не найден"));

        if (receptionRepository.existsByOrderId(orderId)) {
            model.addAttribute(
                    "record",
                    receptionRepository.findByOrderId(orderId).orElseThrow()
            );
            model.addAttribute("alreadyReceived", true);
        } else {
            model.addAttribute("record", new ReceptionRecord());
            model.addAttribute("alreadyReceived", false);
        }

        model.addAttribute("order", order);

        return "employee/reception-form";
    }

    @PostMapping("/{orderId}")
    public String saveReception(
            @PathVariable Long orderId,
            @RequestParam(required = false) String conditionDescription,
            @RequestParam(required = false) String defects,
            @RequestParam(required = false) MultipartFile photo,
            org.springframework.security.core.Authentication authentication,
            RedirectAttributes redirectAttributes) {

        var order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Заказ не найден"));

        if (receptionRepository.existsByOrderId(orderId)) {
            redirectAttributes.addFlashAttribute(
                    "error", "Приёмка этого заказа уже оформлена");
            return "redirect:/employee/orders";
        }

        var employee = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Сотрудник не найден"));

        try {
            ReceptionRecord record = new ReceptionRecord();

            record.setOrder(order);
            record.setEmployee(employee);
            record.setConditionDescription(conditionDescription);
            record.setDefects(defects);
            record.setPhotoPath(fileStorageService.savePhoto(photo));

            receptionRepository.save(record);

            redirectAttributes.addFlashAttribute(
                    "success", "Приём вещей успешно оформлен");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());
            return "redirect:/employee/reception/" + orderId;
        }

        return "redirect:/employee/orders";
    }
}
