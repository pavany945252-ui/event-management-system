package com.example.events.controller;

import com.example.events.model.Event;
import com.example.events.repository.UserRepository;
import com.example.events.service.EventService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
public class AdminController {

    private final EventService service;
    private final UserRepository users;

    public AdminController(EventService service, UserRepository users) {
        this.service = service;
        this.users = users;
    }

    @GetMapping("/admin/create")
    public String createForm(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new EventForm());
        }
        addDashboardData(model);
        return "admin-create";
    }

    @PostMapping("/admin/create")
    public String create(@Valid @ModelAttribute("form") EventForm form, BindingResult result, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            addDashboardData(model);
            return "admin-create";
        }
        service.create(form.getTitle().trim(), form.getDate(), form.getVenue().trim(), form.getCapacity());
        ra.addFlashAttribute("message", "Event created. Users can now see and book it.");
        return "redirect:/admin/create";
    }

    @GetMapping("/admin/registrations")
    public String registrations(Model model) {
        model.addAttribute("events", service.listAll());
        return "admin-registrations";
    }

    @PostMapping("/admin/events/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        ra.addFlashAttribute("message", service.delete(id) ? "Event deleted." : "That event no longer exists.");
        return "redirect:/admin/registrations";
    }

    private void addDashboardData(Model model) {
        List<Event> events = service.listAll();
        model.addAttribute("count", events.size());
        model.addAttribute("usersCount", users.count());
        model.addAttribute("registrationCount", events.stream()
                .mapToLong(event -> event.getAttendees().size())
                .sum());
        LocalDate today = LocalDate.now();
        model.addAttribute("upcomingEvents", events.stream()
                .filter(event -> !event.getEventDate().isBefore(today))
                .toList());
    }
}
