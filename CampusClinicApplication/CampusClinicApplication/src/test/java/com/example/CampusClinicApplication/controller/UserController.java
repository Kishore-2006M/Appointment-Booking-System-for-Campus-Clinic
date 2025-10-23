package com.example.CampusClinicApplication.controller;

import com.example.CampusClinicApplication.model.User;
import com.example.CampusClinicApplication.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserRepository repo;

    public UserController(UserRepository repo) { this.repo = repo; }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", repo.findAll());
        return "users";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        User u = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        model.addAttribute("user", u);
        return "edit_user";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable Long id, @ModelAttribute User updated) {
        User u = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        u.setName(updated.getName());
        u.setEmail(updated.getEmail());
        u.setContactNo(updated.getContactNo());
        u.setJoinDate(updated.getJoinDate());
        repo.save(u);
        return "redirect:/users";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        repo.deleteById(id);
        return "redirect:/users";
    }
}
