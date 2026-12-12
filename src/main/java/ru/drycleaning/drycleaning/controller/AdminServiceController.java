
package ru.drycleaning.drycleaning.controller;

import ru.drycleaning.drycleaning.entity.Service;
import ru.drycleaning.drycleaning.repository.ServiceRepository;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/services")
public class AdminServiceController {

    private final ServiceRepository serviceRepository;

    public AdminServiceController(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    // Список услуг, поиск и сортировка
    @GetMapping
    public String services(
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "none") String sort,
            Model model) {

        var services = serviceRepository.findAll();

        if (search != null && !search.trim().isEmpty()) {
            services = serviceRepository
                    .findByNameContainingIgnoreCase(search.trim());
        }

        if ("asc".equals(sort)) {
            services.sort((a, b) ->
                    a.getPrice().compareTo(b.getPrice()));
        } else if ("desc".equals(sort)) {
            services.sort((a, b) ->
                    b.getPrice().compareTo(a.getPrice()));
        }

        model.addAttribute("services", services);
        model.addAttribute("search", search);
        model.addAttribute("sort", sort);

        return "admin/services-list";
    }

    // Форма добавления услуги
    @GetMapping("/new")
    public String newService(Model model) {
        model.addAttribute("service", new Service());
        return "admin/service-form";
    }

    // Сохранение новой услуги
    @PostMapping("/save")
    public String saveService(
            @Valid @ModelAttribute("service") Service service,
            BindingResult result) {

        if (result.hasErrors()) {
            return "admin/service-form";
        }

        service.setActive(true);
        serviceRepository.save(service);

        return "redirect:/admin/services";
    }

    // Форма редактирования услуги
    @GetMapping("/edit/{id}")
    public String editService(
            @PathVariable Long id,
            Model model) {

        Service service = serviceRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Услуга не найдена"));

        model.addAttribute("service", service);

        return "admin/service-form";
    }

    // Обновление услуги
    @PostMapping("/update")
    public String updateService(
            @Valid @ModelAttribute("service") Service service,
            BindingResult result) {

        if (result.hasErrors()) {
            return "admin/service-form";
        }

        Service existingService = serviceRepository.findById(service.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Услуга не найдена"));

        existingService.setName(service.getName());
        existingService.setDescription(service.getDescription());
        existingService.setCategory(service.getCategory());
        existingService.setPrice(service.getPrice());

        serviceRepository.save(existingService);

        return "redirect:/admin/services";
    }

    // Включение и отключение услуги
    @PostMapping("/toggle/{id}")
    public String toggleService(@PathVariable Long id) {

        Service service = serviceRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Услуга не найдена"));

        service.setActive(!service.isActive());
        serviceRepository.save(service);

        return "redirect:/admin/services";
    }
}
