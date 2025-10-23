package com.example.CampusClinicApplication.controller;

import com.example.CampusClinicApplication.repository.AppointmentRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {
    private final AppointmentRepository repo;
    public AdminController(AppointmentRepository repo) { this.repo = repo; }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("appointments", repo.findAll());
        return "admin_dashboard";
    }
}
