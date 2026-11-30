package com.example.events;

import com.example.events.model.Event;
import com.example.events.repository.EventRepository;
import com.example.events.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:event-tests;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class EventManagementIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired EventRepository events;
    @Autowired UserRepository users;

    @BeforeEach
    void clearEvents() {
        events.deleteAll();
    }

    @Test
    void registrationValidatesInputAndRejectsDuplicateEmail() throws Exception {
        mvc.perform(post("/register").with(csrf()).contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "Test User").param("email", "new@example.com").param("password", "secret1"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login?registered"));
        mvc.perform(post("/register").with(csrf()).param("name", "").param("email", "bad").param("password", "x"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Enter your full name.")));
        mvc.perform(post("/register").with(csrf()).param("name", "Again").param("email", "NEW@example.com").param("password", "secret1"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("already registered")));
    }

    @Test
    void loginAcceptsCorrectPasswordAndRejectsWrongPassword() throws Exception {
        mvc.perform(post("/login").with(csrf()).param("username", "user@events.com").param("password", "user123"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/"));
        mvc.perform(post("/login").with(csrf()).param("username", "user@events.com").param("password", "wrong"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login?error"));
    }

    @Test
    @WithMockUser(username = "user@events.com", roles = "USER")
    void bookingAllowsOneSeatAndBlocksFullAndDoubleBooking() throws Exception {
        Event event = events.save(new Event("One seat", LocalDate.now().plusDays(1), "Online", 1));
        mvc.perform(post("/events/{id}/book", event.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/events")).andExpect(status().isOk()).andExpect(content().string(containsString("You are registered")));
        mvc.perform(post("/events/{id}/book", event.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash()
                        .attribute("error", "You have already booked this event."));
        mvc.perform(post("/events/{id}/cancel", event.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "user@events.com", roles = "USER")
    void fullEventCannotBeBooked() throws Exception {
        Event event = events.save(new Event("Full", LocalDate.now().plusDays(1), "Online", 1));
        event.getAttendees().add(users.findByEmail("admin@events.com").orElseThrow());
        events.saveAndFlush(event);
        mvc.perform(post("/events/{id}/book", event.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash()
                        .attribute("error", "This event is sold out."));
        mvc.perform(get("/events")).andExpect(status().isOk()).andExpect(content().string(containsString("Sold out")));
    }

    @Test
    void logoutReturnsToLoginWithConfirmation() throws Exception {
        mvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    @WithMockUser(username = "user@events.com", roles = "USER")
    void userCannotOpenAdminPages() throws Exception {
        mvc.perform(get("/admin/create")).andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/error/403"));
        mvc.perform(get("/admin/registrations")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@events.com", roles = "ADMIN")
    void adminDashboardShowsAccountBookingAndUpcomingEventCounts() throws Exception {
        Event event = events.save(new Event("Upcoming concert", LocalDate.now().plusDays(2), "Hall", 5));
        event.getAttendees().add(users.findByEmail("user@events.com").orElseThrow());
        events.saveAndFlush(event);

        mvc.perform(get("/admin/create"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Registered accounts")))
                .andExpect(content().string(containsString("Total bookings")))
                .andExpect(content().string(containsString("Upcoming concert")))
                .andExpect(content().string(containsString("1 / 5 booked")));
    }

    @Test
    @WithMockUser(username = "admin@events.com", roles = "ADMIN")
    void adminCanCreateValidEventAndInvalidInputIsRejected() throws Exception {
        mvc.perform(post("/admin/create").with(csrf()).param("title", "Valid event")
                        .param("date", LocalDate.now().plusDays(3).toString()).param("venue", "Online").param("capacity", "5"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(post("/admin/create").with(csrf()).param("title", " ").param("date", "")
                        .param("venue", " ").param("capacity", "0"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Enter a title.")));
    }

    @Test
    @WithMockUser(username = "admin@events.com", roles = "ADMIN")
    void adminCanSeeAttendeesAndDeleteEvent() throws Exception {
        Event event = events.save(new Event("Listed event", LocalDate.now().plusDays(2), "Hall", 5));
        event.getAttendees().add(users.findByEmail("user@events.com").orElseThrow());
        events.saveAndFlush(event);
        mvc.perform(get("/admin/registrations")).andExpect(status().isOk())
                .andExpect(content().string(containsString("user@events.com")));
        mvc.perform(post("/admin/events/{id}/delete", event.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());
        org.junit.jupiter.api.Assertions.assertFalse(events.existsById(event.getId()));
    }

    @Test
    @WithMockUser(username = "user@events.com", roles = "USER")
    void unknownPageUsesCustomNotFoundTemplate() throws Exception {
        mvc.perform(get("/error/404"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"))
                .andExpect(content().string(containsString("Page not found")));
    }
}
