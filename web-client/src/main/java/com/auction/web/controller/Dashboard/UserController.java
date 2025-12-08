package com.auction.web.controller.Dashboard;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDateTime;
import com.auction.web.repository.UserRepository;
import com.auction.web.model.User;

@Controller
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @RequestMapping("/dashboard/users")
    public String usersPage(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "dashboard/users";
    }

    @GetMapping("/dashboard/users/add")
    public String addUserForm(Model model) {
        return "dashboard/add_user";
    }

    @PostMapping("/dashboard/users")
    public String createUser(@RequestParam String name,
                             @RequestParam String email,
                             @RequestParam String password,
                             @RequestParam(defaultValue = "bidder") String role,
                             @RequestParam(defaultValue = "active") String status,
                             @RequestParam(name = "phone_number", required = false) String phoneNumber) {

        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(password);
        u.setRole(role);
        u.setStatus(status);
        u.setPhoneNumber(phoneNumber);
        LocalDateTime now = LocalDateTime.now();
        u.setCreatedAt(now);
        u.setUpdatedAt(now);

        userRepository.save(u);

        return "redirect:/dashboard/users";
    }

    @GetMapping("/dashboard/users/edit/{id}")
    public String editUserForm(@org.springframework.web.bind.annotation.PathVariable Long id, Model model) {
        var userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return "redirect:/dashboard/users";
        }
        model.addAttribute("user", userOpt.get());
        return "dashboard/edit_user";
    }

    @PostMapping("/dashboard/users/update")
    public String updateUser(@RequestParam Long id,
                             @RequestParam String name,
                             @RequestParam String email,
                             @RequestParam(required = false) String password,
                             @RequestParam String role,
                             @RequestParam String status,
                             @RequestParam(name = "phone_number", required = false) String phoneNumber) {

        var userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) return "redirect:/dashboard/users";
        var u = userOpt.get();
        u.setName(name);
        u.setEmail(email);
        if (password != null && !password.isBlank()) {
            u.setPassword(password);
        }
        u.setRole(role);
        u.setStatus(status);
        u.setPhoneNumber(phoneNumber);
        u.setUpdatedAt(LocalDateTime.now());
        userRepository.save(u);
        return "redirect:/dashboard/users";
    }

    @PostMapping("/dashboard/users/delete/{id}")
    public String deleteUser(@org.springframework.web.bind.annotation.PathVariable Long id) {
        userRepository.deleteById(id);
        return "redirect:/dashboard/users";
    }

    @GetMapping("/dashboard/users/{id}")
    public String viewUser(@PathVariable Long id, Model model) {
        var userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return "redirect:/dashboard/users";
        }
        model.addAttribute("user", userOpt.get());
        return "dashboard/user_profile";
    }
}