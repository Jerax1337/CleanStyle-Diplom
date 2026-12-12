
package ru.drycleaning.drycleaning.controller;

import ru.drycleaning.drycleaning.entity.User;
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
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;

    public AdminUserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public String users(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin/users";
    }

    @PostMapping("/update-role/{id}")
    public String updateRole(
            @PathVariable Long id,
            @RequestParam String role,
            RedirectAttributes redirectAttributes) {

        if (!role.equals("CLIENT")
                && !role.equals("EMPLOYEE")
                && !role.equals("COURIER")
                && !role.equals("DIRECTOR")) {

            redirectAttributes.addFlashAttribute(
                    "error", "Недопустимая роль пользователя");

            return "redirect:/admin/users";
        }

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Пользователь не найден"));

        user.setRole(role);
        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "success", "Роль пользователя обновлена");

        return "redirect:/admin/users";
    }

    @PostMapping("/toggle/{id}")
    public String toggleUser(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Пользователь не найден"));

        if ("DIRECTOR".equals(user.getRole())) {
            redirectAttributes.addFlashAttribute(
                    "error", "Нельзя заблокировать учётную запись директора");

            return "redirect:/admin/users";
        }

        user.setActive(!user.isActive());
        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "success", "Статус пользователя изменён");

        return "redirect:/admin/users";
    }
}
