package com.pawcare.admin;

import com.pawcare.entity.Customer;
import com.pawcare.provider.Provider;
import com.pawcare.provider.ProviderRepository;
import com.pawcare.repository.BookingRepository;
import com.pawcare.repository.CustomerRepository;
import com.pawcare.repository.ReviewRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    /** One row of the user table. Deliberately carries no password. */
    public static class UserRow {
        private final long id;
        private final String name, email, role;
        private final boolean banned;

        UserRow(long id, String name, String email, String role, boolean banned) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.role = role;
            this.banned = banned;
        }

        public long getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getRole() { return role; }
        public boolean isBanned() { return banned; }
    }

    private final CustomerRepository customers;
    private final ProviderRepository providers;
    private final ReviewRepository reviews;
    private final BookingRepository bookings;

    public AdminController(CustomerRepository customers, ProviderRepository providers,
                           ReviewRepository reviews, BookingRepository bookings) {
        this.customers = customers;
        this.providers = providers;
        this.reviews = reviews;
        this.bookings = bookings;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "admin/login";
    }

    @GetMapping({"", "/adminPanel"})
    public String adminPanel(Model model) {
        List<Customer> allCustomers = customers.findAll();
        List<Provider> allProviders = providers.findAll();

        List<UserRow> users = new ArrayList<>();
        allCustomers.forEach(c -> users.add(
                new UserRow(c.getId(), c.getUsername(), c.getEmail(), "CUSTOMER", c.isBanned())));
        allProviders.forEach(p -> users.add(
                new UserRow(p.getProviderID(), p.getName(), p.getEmail(), "PROVIDER", p.isBanned())));

        LocalDateTime oneMonthAgo = LocalDateTime.now().minusMonths(1);
        long newUsers =
                allCustomers.stream().filter(c -> c.getCreatedAt() != null && c.getCreatedAt().isAfter(oneMonthAgo)).count()
              + allProviders.stream().filter(p -> p.getCreatedAt() != null && p.getCreatedAt().isAfter(oneMonthAgo)).count();

        model.addAttribute("users", users);
        model.addAttribute("totalUsers", users.size());
        model.addAttribute("totalCustomers", allCustomers.size());
        model.addAttribute("totalProviders", allProviders.size());
        model.addAttribute("totalReviews", reviews.count());
        model.addAttribute("flaggedReviewsCount", reviews.findByFlagged(true).size());
        model.addAttribute("totalAppointments", bookings.count());
        model.addAttribute("newUsersInLastMonth", newUsers);
        return "admin/panel";
    }

    @PutMapping("/users/CUSTOMER/{id}/toggle-ban")
    @ResponseBody
    public Map<String, Boolean> toggleCustomerBan(@PathVariable Long id) {
        Customer customer = customers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        customer.setBanned(!customer.isBanned());
        customers.save(customer);
        return Map.of("banned", customer.isBanned());
    }

    @PutMapping("/users/PROVIDER/{id}/toggle-ban")
    @ResponseBody
    public Map<String, Boolean> toggleProviderBan(@PathVariable Integer id) {
        Provider provider = providers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        provider.setBanned(!provider.isBanned());
        providers.save(provider);
        return Map.of("banned", provider.isBanned());
    }
}
