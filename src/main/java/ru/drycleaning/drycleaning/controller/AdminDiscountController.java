
package ru.drycleaning.drycleaning.controller;

import ru.drycleaning.drycleaning.entity.Discount;
import ru.drycleaning.drycleaning.repository.DiscountRepository;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/discounts")
public class AdminDiscountController {

    private final DiscountRepository discountRepository;

    public AdminDiscountController(DiscountRepository discountRepository) {
        this.discountRepository = discountRepository;
    }

    @GetMapping
    public String discounts(Model model) {
        model.addAttribute(
                "discounts",
                discountRepository.findAllByOrderByIdDesc()
        );

        return "admin/discounts";
    }

    @GetMapping("/new")
    public String newDiscount(Model model) {
        model.addAttribute("discount", new Discount());
        return "admin/discount-form";
    }

    @PostMapping("/save")
    public String saveDiscount(
            @Valid @ModelAttribute("discount") Discount discount,
            BindingResult result) {

        if (result.hasErrors()) {
            return "admin/discount-form";
        }

        if (discount.getEndDate().isBefore(discount.getStartDate())) {
            result.rejectValue(
                    "endDate",
                    "date.invalid",
                    "Дата окончания не может быть раньше даты начала"
            );

            return "admin/discount-form";
        }

        discount.setActive(true);
        discountRepository.save(discount);

        return "redirect:/admin/discounts";
    }

    @PostMapping("/toggle/{id}")
    public String toggleDiscount(@PathVariable Long id) {

        Discount discount = discountRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Скидка не найдена"));

        discount.setActive(!discount.isActive());
        discountRepository.save(discount);

        return "redirect:/admin/discounts";
    }
}
