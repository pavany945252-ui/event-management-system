package com.example.events.controller;

import com.example.events.service.EventService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @GetMapping("/events")
    public String events(Model model, Principal principal) {
        model.addAttribute("events", service.listAll());
        model.addAttribute("bookedIds", service.bookedEventIds(principal.getName()));
        return "events";
    }

    @PostMapping("/events/{id}/book")
    public String book(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            var event = service.book(id, principal.getName());
            ra.addFlashAttribute("message", "Booked: " + event.getTitle() + ".");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/events";
    }

    @PostMapping("/events/{id}/cancel")
    public String cancel(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            service.cancel(id, principal.getName());
            ra.addFlashAttribute("message", "Booking cancelled.");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/events";
    }
}
